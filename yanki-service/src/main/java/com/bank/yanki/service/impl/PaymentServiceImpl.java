package com.bank.yanki.service.impl;

import com.bank.yanki.dto.PaymentRequestDto;
import com.bank.yanki.dto.PaymentResponseDto;
import com.bank.yanki.event.YankiBankOperationRequestEvent;
import com.bank.yanki.exception.InsufficientBalanceException;
import com.bank.yanki.exception.WalletNotFoundException;
import com.bank.yanki.model.PaymentStatus;
import com.bank.yanki.model.Wallet;
import com.bank.yanki.model.WalletPayment;
import com.bank.yanki.model.WalletStatus;
import com.bank.yanki.repository.WalletPaymentRepository;
import com.bank.yanki.repository.WalletRepository;
import com.bank.yanki.service.PaymentService;
import com.bank.yanki.service.YankiEventPublisher;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment service for Yanki wallet-to-wallet transfers.
 *
 * <p>Payment routing logic:
 * <ol>
 *   <li>Load both wallets from MongoDB (phone number is the address).</li>
 *   <li>Validate both wallets are ACTIVE.</li>
 *   <li>Determine whether a bank account is involved on either side.</li>
 *   <li>Execute the transfer synchronously (no debit card) or asynchronously
 *       via Kafka (debit card present on either side).</li>
 * </ol>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    /** Payment description prefix used when publishing bank events. */
    private static final String YANKI_PAYMENT_PREFIX = "Yanki payment: ";

    /** Wallet repository. */
    private final WalletRepository walletRepository;

    /** Payment record repository. */
    private final WalletPaymentRepository paymentRepository;

    /** Kafka event publisher. */
    private final YankiEventPublisher eventPublisher;

    /** {@inheritDoc} */
    @Override
    public Single<PaymentResponseDto> sendPayment(final PaymentRequestDto request) {
        log.info("Payment request from={} to={} amount={}",
                request.getSenderPhone(), request.getReceiverPhone(), request.getAmount());

        Mono<PaymentResponseDto> flow =
                Mono.zip(
                                resolveActiveWallet(request.getSenderPhone()),
                                resolveActiveWallet(request.getReceiverPhone()))
                        .flatMap(tuple -> executePayment(
                                tuple.getT1(), tuple.getT2(), request));

        return RxJava3Adapter.monoToSingle(flow);
    }

    /**
     * Dispatches to the correct payment strategy based on whether wallets
     * have linked bank accounts.
     */
    private Mono<PaymentResponseDto> executePayment(final Wallet sender,
                                                     final Wallet receiver,
                                                     final PaymentRequestDto request) {
        boolean senderLinked = sender.getLinkedAccountId() != null;
        boolean receiverLinked = receiver.getLinkedAccountId() != null;

        if (!senderLinked && !receiverLinked) {
            // Strategy A: pure internal transfer — synchronous, no Kafka needed
            return executeInternalTransfer(sender, receiver, request);
        }

        // Strategy B/C/D: at least one bank account involved — create PENDING payment
        // and publish Kafka event(s); receiver credit is chained in the consumer
        return createPendingPayment(sender, receiver, request)
                .flatMap(payment -> {
                    if (senderLinked) {
                        // Debit sender's bank account first; credit receiver after confirmation
                        eventPublisher.publishBankOperationRequest(
                                buildBankOpEvent(payment.getId(), "DEBIT",
                                        sender.getLinkedAccountId(),
                                        request.getAmount(), request.getDescription()));
                    } else {
                        // Sender has no debit card: deduct from internal balance immediately
                        // then publish CREDIT for receiver's bank account
                        sender.setBalance(sender.getBalance().subtract(request.getAmount()));
                        walletRepository.save(sender).subscribe(
                                w -> log.debug("Sender {} internal balance updated", w.getPhoneNumber()),
                                err -> log.error("Failed to update sender balance: {}",
                                        err.getMessage()));

                        eventPublisher.publishBankOperationRequest(
                                buildBankOpEvent(payment.getId(), "CREDIT",
                                        receiver.getLinkedAccountId(),
                                        request.getAmount(), request.getDescription()));
                    }
                    return Mono.just(toDto(payment));
                });
    }

    /**
     * Synchronous internal balance transfer when neither wallet has a linked debit card.
     * Validates sender balance, updates both wallets atomically (sequential saves),
     * and persists a COMPLETED payment record.
     */
    private Mono<PaymentResponseDto> executeInternalTransfer(final Wallet sender,
                                                              final Wallet receiver,
                                                              final PaymentRequestDto request) {
        BigDecimal amount = request.getAmount();

        if (sender.getBalance().compareTo(amount) < 0) {
            return Mono.error(new InsufficientBalanceException(
                    "Insufficient balance: available=" + sender.getBalance()
                            + " requested=" + amount));
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        sender.setUpdatedAt(LocalDateTime.now());
        receiver.setBalance(receiver.getBalance().add(amount));
        receiver.setUpdatedAt(LocalDateTime.now());

        WalletPayment payment = WalletPayment.builder()
                .senderPhone(sender.getPhoneNumber())
                .receiverPhone(receiver.getPhoneNumber())
                .amount(amount)
                .description(request.getDescription())
                .status(PaymentStatus.COMPLETED)
                .senderBankDebited(false)
                .receiverBankCredited(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return walletRepository.save(sender)
                .then(walletRepository.save(receiver))
                .then(paymentRepository.save(payment))
                .map(this::toDto);
    }

    /** Creates a PENDING payment record to be resolved via Kafka. */
    private Mono<WalletPayment> createPendingPayment(final Wallet sender,
                                                      final Wallet receiver,
                                                      final PaymentRequestDto request) {
        WalletPayment payment = WalletPayment.builder()
                .senderPhone(sender.getPhoneNumber())
                .receiverPhone(receiver.getPhoneNumber())
                .amount(request.getAmount())
                .description(request.getDescription())
                .status(PaymentStatus.PENDING)
                .senderBankDebited(sender.getLinkedAccountId() == null) // already handled if no debit card
                .receiverBankCredited(receiver.getLinkedAccountId() == null)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return paymentRepository.save(payment);
    }

    /** Builds a bank operation request event from payment context. */
    private YankiBankOperationRequestEvent buildBankOpEvent(final String paymentId,
                                                             final String operationType,
                                                             final String accountId,
                                                             final BigDecimal amount,
                                                             final String description) {
        return YankiBankOperationRequestEvent.builder()
                .paymentId(paymentId)
                .operationType(operationType)
                .accountId(accountId)
                .amount(amount)
                .description(YANKI_PAYMENT_PREFIX + description)
                .build();
    }

    /** {@inheritDoc} */
    @Override
    public Observable<PaymentResponseDto> findSentPayments(final String phoneNumber) {
        return RxJava3Adapter.fluxToObservable(
                paymentRepository.findBySenderPhoneOrderByCreatedAtDesc(phoneNumber)
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<PaymentResponseDto> findReceivedPayments(final String phoneNumber) {
        return RxJava3Adapter.fluxToObservable(
                paymentRepository.findByReceiverPhoneOrderByCreatedAtDesc(phoneNumber)
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public void applyBankOperationResult(final String paymentId, final String operationType,
                                          final boolean success, final String errorMessage) {
        paymentRepository.findById(paymentId)
                .flatMap(payment -> {
                    if (!success) {
                        payment.setStatus(PaymentStatus.FAILED);
                        payment.setFailureReason(errorMessage);
                        payment.setUpdatedAt(LocalDateTime.now());
                        return paymentRepository.save(payment);
                    }

                    if ("DEBIT".equals(operationType)) {
                        payment.setSenderBankDebited(true);
                        payment.setUpdatedAt(LocalDateTime.now());

                        // If receiver also needs a bank credit, chain the CREDIT event
                        if (!payment.isReceiverBankCredited()) {
                            return paymentRepository.save(payment)
                                    .flatMap(saved -> chainReceiverCredit(saved));
                        }
                    } else if ("CREDIT".equals(operationType)) {
                        payment.setReceiverBankCredited(true);
                        payment.setUpdatedAt(LocalDateTime.now());
                    }

                    // Mark COMPLETED when both sides are settled
                    if (payment.isSenderBankDebited() && payment.isReceiverBankCredited()) {
                        payment.setStatus(PaymentStatus.COMPLETED);
                    }

                    return paymentRepository.save(payment);
                })
                .subscribe(
                        p -> log.info("Payment {} updated — status={}", paymentId, p.getStatus()),
                        err -> log.error("Failed to apply bank op result paymentId={}: {}",
                                paymentId, err.getMessage()));
    }

    /**
     * Chains a CREDIT event to the receiver's bank account after the sender DEBIT is confirmed.
     * Only triggered when the receiver also has a linked debit card.
     */
    private Mono<WalletPayment> chainReceiverCredit(final WalletPayment payment) {
        return walletRepository.findByPhoneNumber(payment.getReceiverPhone())
                .flatMap(receiver -> {
                    if (receiver.getLinkedAccountId() != null) {
                        eventPublisher.publishBankOperationRequest(
                                buildBankOpEvent(payment.getId(), "CREDIT",
                                        receiver.getLinkedAccountId(),
                                        payment.getAmount(), payment.getDescription()));
                    } else {
                        // Receiver has no bank account: credit internal balance directly
                        receiver.setBalance(receiver.getBalance().add(payment.getAmount()));
                        receiver.setUpdatedAt(LocalDateTime.now());
                        walletRepository.save(receiver).subscribe();

                        payment.setReceiverBankCredited(true);
                        payment.setStatus(PaymentStatus.COMPLETED);
                    }
                    return paymentRepository.save(payment);
                });
    }

    /**
     * Loads a wallet and validates it is ACTIVE.
     *
     * @param phoneNumber wallet phone number
     * @return Mono with the active wallet
     */
    private Mono<Wallet> resolveActiveWallet(final String phoneNumber) {
        return walletRepository.findByPhoneNumber(phoneNumber)
                .switchIfEmpty(Mono.error(
                        new WalletNotFoundException("Wallet not found: " + phoneNumber)))
                .flatMap(wallet -> {
                    if (wallet.getStatus() != WalletStatus.ACTIVE) {
                        return Mono.error(new IllegalStateException(
                                "Wallet is not active: " + phoneNumber
                                        + " status=" + wallet.getStatus()));
                    }
                    return Mono.just(wallet);
                });
    }

    private PaymentResponseDto toDto(final WalletPayment payment) {
        return PaymentResponseDto.builder()
                .id(payment.getId())
                .senderPhone(payment.getSenderPhone())
                .receiverPhone(payment.getReceiverPhone())
                .amount(payment.getAmount())
                .description(payment.getDescription())
                .status(payment.getStatus())
                .failureReason(payment.getFailureReason())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
