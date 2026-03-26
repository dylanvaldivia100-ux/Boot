package com.bank.credit.repository;

import com.bank.credit.model.Credit;
import com.bank.credit.model.CreditType;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Reactive repository for Credit entities. */
@Repository
public interface CreditRepository extends ReactiveMongoRepository<Credit, String> {

    /** Finds all credits for a given customer. */
    Flux<Credit> findByCustomerId(String customerId);

    /** Counts personal credits for a customer to enforce the one-credit rule. */
    Mono<Long> countByCustomerIdAndCreditType(String customerId, CreditType creditType);

    /**
     * Checks whether a customer has at least one overdue active credit.
     * A credit is overdue when it is ACTIVE, has remaining balance,
     * and its end date is before today.
     * @param customerId   customer identifier
     * @param status       credit status to filter (ACTIVE)
     * @param endDate      reference date (today)
     * @param zero         minimum remaining balance threshold (0)
     * @return Mono true if any overdue credit exists
     */
    Mono<Boolean> existsByCustomerIdAndStatusAndEndDateBeforeAndRemainingBalanceGreaterThan(
            String customerId,
            String status,
            LocalDate endDate,
            BigDecimal zero);
}