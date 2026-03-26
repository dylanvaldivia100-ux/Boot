package com.bank.account.service;

import com.bank.account.event.YankiBankOperationRequestEvent;
import com.bank.account.event.YankiBankOperationResponseEvent;
import com.bank.account.event.YankiDebitCardLinkRequestEvent;
import com.bank.account.event.YankiDebitCardLinkResponseEvent;
import com.bank.account.model.BankAccount;
import com.bank.account.model.DebitCard;
import com.bank.account.model.DebitCardStatus;
import com.bank.account.model.Transaction;
import com.bank.account.model.TransactionType;
import com.bank.account.repository.BankAccountRepository;
import com.bank.account.repository.DebitCardRepository;
import com.bank.account.repository.TransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Kafka consumer for Yanki request events in account-service.
 * Handles two types of requests from yanki-service:
 * <ol>
 *   <li>Debit card link validation — verifies the card exists and is ACTIVE,
 *       then responds with the associated accountId.</li>
 *   <li>Bank account operation (DEBIT/CREDIT) — executes withdrawal or deposit
 *       on the linked bank account and responds with the result.</li>
 * </ol>
 *
 * <p>No REST calls are made between services — all communication is via Kafka.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class YankiEventConsumer {

    /** Debit card repository for card lookup and validation. */
    private final DebitCardRepository debitCardRepository;

    /** Bank account repository for balance operations. */
    private final BankAccountRepository bankAccountRepository;

    /** Transaction repository to persist the generated transaction record. */
    private final TransactionRepository transactionRepository;

    /** Kafka template for publishing Yanki response events. */
    private final KafkaTemplate<String, Object> yankiResponseKafkaTemplate;

    /** JSON deserializer. */
    private final ObjectMapper objectMapper;

    /** Topic for debit card link responses (account-service → yanki-service). */
    @Value("${kafka.topics.yanki-debitcard-link-response:yanki.debitcard.link.response}")
    private String debitCardLinkResponseTopic;

    /** Topic for bank operation responses (account-service → yanki-service). */
    @Value("${kafka.topics.yanki-payment-bank-response:yanki.payment.bank.response}")
    private String paymentBankResponseTopic;

    /**
     * Validates a debit card link request from yanki-service.
     * Looks up the debit card by card number and verifies it is ACTIVE.
     * Publishes the result — with accountId on success — back to yanki-service.
     *
     * @param payload JSON-serialized {@link YankiDebitCardLinkRequestEvent}
     * @param ack     manual acknowledgment
     */
    @KafkaListener(
            topics = "${kafka.topics.yanki-debitcard-link-request:yanki.debitcard.link.request}",
            groupId = "account-service-yanki-group",
            containerFactory = "yankiKafkaListenerContainerFactory")
    public void handleDebitCardLinkRequest(
            @Payload final String payload, final Acknowledgment ack) {
        try {
            YankiDebitCardLinkRequestEvent event =
                    objectMapper.readValue(payload, YankiDebitCardLinkRequestEvent.class);

            log.info("Received Yanki debit card link request — walletId={} card={}",
                    event.getWalletId(), event.getDebitCardNumber());

            debitCardRepository.findByCardNumber(event.getDebitCardNumber())
                    .flatMap(card -> validateAndBuildLinkResponse(card, event))
                    .switchIfEmpty(buildFailedLinkResponse(event,
                            "Debit card not found: " + event.getDebitCardNumber()))
                    .doOnNext(response -> publishResponse(
                            debitCardLinkResponseTopic, event.getWalletId(), response))
                    .subscribe(
                            r -> {
                                log.debug("Debit card link response published walletId={}",
                                        event.getWalletId());
                                ack.acknowledge();
                            },
                            err -> log.error("Error processing debit card link request: {}",
                                    err.getMessage()));

        } catch (Exception ex) {
            log.error("Failed to deserialize debit card link request: {}", ex.getMessage());
        }
    }

    /**
     * Processes a bank account DEBIT or CREDIT operation requested by yanki-service.
     * Applies the balance change, persists a Transaction record and publishes the result.
     *
     * @param payload JSON-serialized {@link YankiBankOperationRequestEvent}
     * @param ack     manual acknowledgment
     */
    @KafkaListener(
            topics = "${kafka.topics.yanki-payment-bank-request:yanki.payment.bank.request}",
            groupId = "account-service-yanki-group",
            containerFactory = "yankiKafkaListenerContainerFactory")
    public void handleBankOperationRequest(
            @Payload final String payload, final Acknowledgment ack) {
        try {
            YankiBankOperationRequestEvent event =
                    objectMapper.readValue(payload, YankiBankOperationRequestEvent.class);

            log.info("Received Yanki bank op request — paymentId={} type={} accountId={}",
                    event.getPaymentId(), event.getOperationType(), event.getAccountId());

            bankAccountRepository.findById(event.getAccountId())
                    .flatMap(account -> executeBankOperation(account, event))
                    .switchIfEmpty(buildFailedBankResponse(event,
                            "Account not found: " + event.getAccountId()))
                    .doOnNext(response -> publishResponse(
                            paymentBankResponseTopic, event.getPaymentId(), response))
                    .subscribe(
                            r -> {
                                log.debug("Bank op response published paymentId={}",
                                        event.getPaymentId());
                                ack.acknowledge();
                            },
                            err -> {
                                log.error("Error processing bank op request paymentId={}: {}",
                                        event.getPaymentId(), err.getMessage());
                                publishResponse(paymentBankResponseTopic, event.getPaymentId(),
                                        YankiBankOperationResponseEvent.builder()
                                                .paymentId(event.getPaymentId())
                                                .operationType(event.getOperationType())
                                                .accountId(event.getAccountId())
                                                .success(false)
                                                .errorMessage(err.getMessage())
                                                .build());
                                ack.acknowledge();
                            });

        } catch (Exception ex) {
            log.error("Failed to deserialize bank operation request: {}", ex.getMessage());
        }
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    /**
     * Validates a debit card is ACTIVE and builds the success/failure link response.
     *
     * @param card  debit card found by card number
     * @param event original link request
     * @return Mono with the response event
     */
    private Mono<YankiDebitCardLinkResponseEvent> validateAndBuildLinkResponse(
            final DebitCard card, final YankiDebitCardLinkRequestEvent event) {

        if (card.getStatus() != DebitCardStatus.ACTIVE) {
            return buildFailedLinkResponse(event,
                    "Debit card is not ACTIVE — status=" + card.getStatus());
        }

        return Mono.just(YankiDebitCardLinkResponseEvent.builder()
                .walletId(event.getWalletId())
                .debitCardNumber(event.getDebitCardNumber())
                .accountId(card.getAccountId())
                .success(true)
                .build());
    }

    private Mono<YankiDebitCardLinkResponseEvent> buildFailedLinkResponse(
            final YankiDebitCardLinkRequestEvent event, final String reason) {
        log.warn("Debit card link failed — walletId={} reason={}", event.getWalletId(), reason);
        return Mono.just(YankiDebitCardLinkResponseEvent.builder()
                .walletId(event.getWalletId())
                .debitCardNumber(event.getDebitCardNumber())
                .success(false)
                .errorMessage(reason)
                .build());
    }

    /**
     * Executes the bank account DEBIT or CREDIT, persists a Transaction record
     * and returns the response event.
     *
     * @param account target bank account
     * @param event   operation request
     * @return Mono with the response event
     */
    private Mono<YankiBankOperationResponseEvent> executeBankOperation(
            final BankAccount account, final YankiBankOperationRequestEvent event) {

        if (!"ACTIVE".equals(account.getStatus())) {
            return buildFailedBankResponse(event, "Account is not ACTIVE");
        }

        BigDecimal amount = event.getAmount();

        if ("DEBIT".equals(event.getOperationType())) {
            if (account.getBalance().compareTo(amount) < 0) {
                return buildFailedBankResponse(event,
                        "Insufficient balance: available=" + account.getBalance());
            }
            account.setBalance(account.getBalance().subtract(amount));
        } else {
            account.setBalance(account.getBalance().add(amount));
        }

        account.setUpdatedAt(LocalDateTime.now());

        Transaction tx = Transaction.builder()
                .id(UUID.randomUUID().toString())
                .accountId(account.getId())
                .transactionType("DEBIT".equals(event.getOperationType())
                        ? TransactionType.WITHDRAWAL : TransactionType.DEPOSIT)
                .amount(amount)
                .commission(BigDecimal.ZERO)
                .balanceAfter(account.getBalance())
                .description(event.getDescription())
                .transactionDate(LocalDateTime.now())
                .build();

        return bankAccountRepository.save(account)
                .then(transactionRepository.save(tx))
                .map(savedTx -> YankiBankOperationResponseEvent.builder()
                        .paymentId(event.getPaymentId())
                        .operationType(event.getOperationType())
                        .accountId(account.getId())
                        .balanceAfter(account.getBalance())
                        .success(true)
                        .build());
    }

    private Mono<YankiBankOperationResponseEvent> buildFailedBankResponse(
            final YankiBankOperationRequestEvent event, final String reason) {
        log.warn("Bank op failed — paymentId={} reason={}", event.getPaymentId(), reason);
        return Mono.just(YankiBankOperationResponseEvent.builder()
                .paymentId(event.getPaymentId())
                .operationType(event.getOperationType())
                .accountId(event.getAccountId())
                .success(false)
                .errorMessage(reason)
                .build());
    }

    /** Publishes an event to the given Kafka topic with fire-and-forget semantics. */
    private void publishResponse(final String topic, final String key, final Object event) {
        try {
            yankiResponseKafkaTemplate.send(topic, key, event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Failed to publish Yanki response to topic={} key={}: {}",
                                    topic, key, ex.getMessage());
                        } else {
                            log.debug("Yanki response published topic={} key={} partition={}",
                                    topic, key, result.getRecordMetadata().partition());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Kafka unavailable — Yanki response not published: {}", ex.getMessage());
        }
    }
}
