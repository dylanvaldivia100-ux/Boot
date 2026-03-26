package com.bank.yanki.controller;

import com.bank.yanki.dto.LinkDebitCardRequestDto;
import com.bank.yanki.dto.PaymentRequestDto;
import com.bank.yanki.dto.PaymentResponseDto;
import com.bank.yanki.dto.WalletRequestDto;
import com.bank.yanki.dto.WalletResponseDto;
import com.bank.yanki.service.PaymentService;
import com.bank.yanki.service.WalletService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reactive REST controller for the Yanki mobile wallet.
 * All return types use RxJava3 ({@link Single} / {@link Observable})
 * integrated with Spring WebFlux.
 */
@RestController
@RequestMapping("/api/v1/yanki")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Yanki Wallet", description = "Mobile wallet — create, pay and link debit card")
public class WalletController {

    /** Wallet lifecycle service. */
    private final WalletService walletService;

    /** Payment service. */
    private final PaymentService paymentService;

    // ── Wallet CRUD ────────────────────────────────────────────────────────────

    /**
     * Creates a new Yanki wallet.
     * No bank account is required — only a document number, phone, IMEI and email.
     *
     * @param request wallet creation data
     * @return Single with the created wallet
     */
    @PostMapping("/wallets")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a Yanki mobile wallet")
    public Single<WalletResponseDto> createWallet(
            @RequestBody final WalletRequestDto request) {
        log.debug("POST /api/v1/yanki/wallets phone={}", request.getPhoneNumber());
        return walletService.create(request);
    }

    /**
     * Returns a wallet by its identifier.
     *
     * @param id wallet identifier
     * @return Single with the wallet
     */
    @GetMapping("/wallets/{id}")
    @Operation(summary = "Get wallet by ID")
    public Single<WalletResponseDto> findById(@PathVariable final String id) {
        log.debug("GET /api/v1/yanki/wallets/{}", id);
        return walletService.findById(id);
    }

    /**
     * Returns a wallet by phone number.
     * Result is cached in Redis for fast lookup.
     *
     * @param phoneNumber mobile phone number
     * @return Single with the wallet
     */
    @GetMapping("/wallets/phone/{phoneNumber}")
    @Operation(summary = "Get wallet by phone number")
    public Single<WalletResponseDto> findByPhone(
            @PathVariable final String phoneNumber) {
        log.debug("GET /api/v1/yanki/wallets/phone/{}", phoneNumber);
        return walletService.findByPhoneNumber(phoneNumber);
    }

    /**
     * Associates a bank debit card with this wallet.
     * The linking is asynchronous: the wallet status changes to LINKING_CARD
     * while account-service validates the card via Kafka.
     * Poll {@code GET /wallets/{id}} to check when status returns to ACTIVE.
     *
     * @param id      wallet identifier
     * @param request debit card number to link
     * @return Single with the updated wallet (status = LINKING_CARD)
     */
    @PostMapping("/wallets/{id}/link-debit-card")
    @Operation(summary = "Link a bank debit card to the wallet (async via Kafka)")
    public Single<WalletResponseDto> linkDebitCard(
            @PathVariable final String id,
            @RequestBody final LinkDebitCardRequestDto request) {
        log.debug("POST /api/v1/yanki/wallets/{}/link-debit-card card={}",
                id, request.getDebitCardNumber());
        return walletService.linkDebitCard(id, request);
    }

    // ── Payments ───────────────────────────────────────────────────────────────

    /**
     * Sends a payment to another Yanki wallet using the receiver's phone number.
     * Returns COMPLETED immediately when neither wallet has a linked debit card.
     * Returns PENDING when a bank account operation is required (resolved via Kafka).
     *
     * @param request payment details (senderPhone, receiverPhone, amount)
     * @return Single with the payment record
     */
    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Send payment to another Yanki wallet by phone number")
    public Single<PaymentResponseDto> sendPayment(
            @RequestBody final PaymentRequestDto request) {
        log.debug("POST /api/v1/yanki/payments from={} to={} amount={}",
                request.getSenderPhone(), request.getReceiverPhone(), request.getAmount());
        return paymentService.sendPayment(request);
    }

    /**
     * Returns all payments sent from a phone number, newest first.
     *
     * @param phoneNumber sender's phone number
     * @return Observable stream of payment records
     */
    @GetMapping("/payments/sent/{phoneNumber}")
    @Operation(summary = "Get all payments sent from a phone number")
    public Observable<PaymentResponseDto> getSentPayments(
            @PathVariable final String phoneNumber) {
        log.debug("GET /api/v1/yanki/payments/sent/{}", phoneNumber);
        return paymentService.findSentPayments(phoneNumber);
    }

    /**
     * Returns all payments received by a phone number, newest first.
     *
     * @param phoneNumber receiver's phone number
     * @return Observable stream of payment records
     */
    @GetMapping("/payments/received/{phoneNumber}")
    @Operation(summary = "Get all payments received by a phone number")
    public Observable<PaymentResponseDto> getReceivedPayments(
            @PathVariable final String phoneNumber) {
        log.debug("GET /api/v1/yanki/payments/received/{}", phoneNumber);
        return paymentService.findReceivedPayments(phoneNumber);
    }
}
