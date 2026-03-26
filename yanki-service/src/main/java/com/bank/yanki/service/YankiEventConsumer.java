package com.bank.yanki.service;

import com.bank.yanki.event.YankiBankOperationResponseEvent;
import com.bank.yanki.event.YankiDebitCardLinkResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for yanki-service.
 * Handles response events published by account-service:
 * <ul>
 *   <li>Debit card link validation results.</li>
 *   <li>Bank account debit/credit operation results.</li>
 * </ul>
 * All events are received as raw JSON strings and deserialized with ObjectMapper
 * to avoid Kafka class-info header coupling between services.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class YankiEventConsumer {

    /** Wallet lifecycle service to apply debit card link results. */
    private final WalletService walletService;

    /** Payment service to apply bank operation results. */
    private final PaymentService paymentService;

    /** JSON deserializer. */
    private final ObjectMapper objectMapper;

    /**
     * Processes the debit card link response from account-service.
     * Updates the wallet: sets linkedAccountId on success,
     * or clears the pending card on failure.
     *
     * @param payload JSON-serialized {@link YankiDebitCardLinkResponseEvent}
     * @param ack     manual acknowledgment — committed only after processing
     */
    @KafkaListener(
            topics = "${kafka.topics.yanki-debitcard-link-response:yanki.debitcard.link.response}",
            groupId = "yanki-service-group",
            containerFactory = "yankiKafkaListenerContainerFactory")
    public void handleDebitCardLinkResponse(
            @Payload final String payload, final Acknowledgment ack) {
        try {
            YankiDebitCardLinkResponseEvent event =
                    objectMapper.readValue(payload, YankiDebitCardLinkResponseEvent.class);

            log.info("Received debit card link response — walletId={} success={}",
                    event.getWalletId(), event.isSuccess());

            walletService.applyDebitCardLinkResult(
                    event.getWalletId(),
                    event.getAccountId(),
                    event.getDebitCardNumber(),
                    event.isSuccess(),
                    event.getErrorMessage());

            ack.acknowledge();

        } catch (Exception ex) {
            log.error("Failed to process debit card link response: {} payload={}",
                    ex.getMessage(), payload);
            // Do not acknowledge — message will be redelivered
        }
    }

    /**
     * Processes the bank operation (DEBIT or CREDIT) response from account-service.
     * Updates the payment status and chains a CREDIT event if needed.
     *
     * @param payload JSON-serialized {@link YankiBankOperationResponseEvent}
     * @param ack     manual acknowledgment
     */
    @KafkaListener(
            topics = "${kafka.topics.yanki-payment-bank-response:yanki.payment.bank.response}",
            groupId = "yanki-service-group",
            containerFactory = "yankiKafkaListenerContainerFactory")
    public void handleBankOperationResponse(
            @Payload final String payload, final Acknowledgment ack) {
        try {
            YankiBankOperationResponseEvent event =
                    objectMapper.readValue(payload, YankiBankOperationResponseEvent.class);

            log.info("Received bank op response — paymentId={} type={} success={}",
                    event.getPaymentId(), event.getOperationType(), event.isSuccess());

            paymentService.applyBankOperationResult(
                    event.getPaymentId(),
                    event.getOperationType(),
                    event.isSuccess(),
                    event.getErrorMessage());

            ack.acknowledge();

        } catch (Exception ex) {
            log.error("Failed to process bank operation response: {} payload={}",
                    ex.getMessage(), payload);
        }
    }
}
