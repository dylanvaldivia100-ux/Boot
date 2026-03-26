package com.bank.account.service.impl;

import com.bank.account.dto.TransferRequestDto;
import com.bank.account.dto.TransferResponseDto;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.exception.BusinessRuleException;
import com.bank.account.exception.InsufficientBalanceException;
import com.bank.account.model.*;
import com.bank.account.repository.BankAccountRepository;
import com.bank.account.repository.TransferRepository;
import com.bank.account.service.TransferService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;

/** Transfer service handling own-account and third-party transfers within the bank. */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransferServiceImpl implements TransferService {

    /** Bank account repository. */
    private final BankAccountRepository bankAccountRepository;

    /** Transfer repository. */
    private final TransferRepository transferRepository;

    /** {@inheritDoc} */
    @Override
    public Single<TransferResponseDto> transfer(final TransferRequestDto req) {
        log.info("Transfer {} from={} to={}", req.getAmount(),
            req.getSourceAccountId(), req.getDestinationAccountId());
        return RxJava3Adapter.monoToSingle(
            bankAccountRepository.findById(req.getSourceAccountId())
                .switchIfEmpty(Mono.error(
                    new AccountNotFoundException("Source account not found")))
                .zipWith(
                    bankAccountRepository.findById(req.getDestinationAccountId())
                        .switchIfEmpty(Mono.error(
                            new AccountNotFoundException("Destination account not found"))),
                    (src, dst) -> new BankAccount[]{src, dst})
                .flatMap(accounts -> executeTransfer(accounts[0], accounts[1], req)));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<TransferResponseDto> findBySourceAccountId(final String accountId) {
        return RxJava3Adapter.fluxToObservable(
            transferRepository.findBySourceAccountId(accountId).map(this::toDto));
    }

    /**
     * Executes the transfer between two accounts.
     * @param src source account
     * @param dst destination account
     * @param req transfer request
     * @return Mono of TransferResponseDto
     */
    private Mono<TransferResponseDto> executeTransfer(
            final BankAccount src,
            final BankAccount dst,
            final TransferRequestDto req) {
        if (!"ACTIVE".equals(src.getStatus())) {
            return Mono.error(new BusinessRuleException("Source account is inactive"));
        }
        if (!"ACTIVE".equals(dst.getStatus())) {
            return Mono.error(new BusinessRuleException("Destination account is inactive"));
        }
        if (src.getBalance().compareTo(req.getAmount()) < 0) {
            return Mono.error(new InsufficientBalanceException(
                "Insufficient balance in source account"));
        }

        TransferType type = src.getCustomerId().equals(dst.getCustomerId())
            ? TransferType.OWN_ACCOUNT : TransferType.THIRD_PARTY;

        src.setBalance(src.getBalance().subtract(req.getAmount()));
        dst.setBalance(dst.getBalance().add(req.getAmount()));
        src.setUpdatedAt(LocalDateTime.now());
        dst.setUpdatedAt(LocalDateTime.now());

        return bankAccountRepository.save(src)
            .then(bankAccountRepository.save(dst))
            .then(transferRepository.save(Transfer.builder()
                .sourceAccountId(req.getSourceAccountId())
                .destinationAccountId(req.getDestinationAccountId())
                .amount(req.getAmount())
                .transferType(type)
                .description(req.getDescription())
                .transferDate(LocalDateTime.now())
                .build()))
            .map(this::toDto);
    }

    /**
     * Maps Transfer to DTO.
     * @param t transfer entity
     * @return DTO
     */
    private TransferResponseDto toDto(final Transfer t) {
        return TransferResponseDto.builder()
            .id(t.getId())
            .sourceAccountId(t.getSourceAccountId())
            .destinationAccountId(t.getDestinationAccountId())
            .amount(t.getAmount())
            .transferType(t.getTransferType())
            .description(t.getDescription())
            .transferDate(t.getTransferDate())
            .build();
    }
}
