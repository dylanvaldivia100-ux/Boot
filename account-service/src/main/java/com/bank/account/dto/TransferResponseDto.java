package com.bank.account.dto;

import com.bank.account.model.TransferType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO returned in transfer responses. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransferResponseDto {

    /** Transfer identifier. */
    private String id;

    /** Source account identifier. */
    private String sourceAccountId;

    /** Destination account identifier. */
    private String destinationAccountId;

    /** Amount transferred. */
    private BigDecimal amount;

    /** Transfer type: OWN_ACCOUNT or THIRD_PARTY. */
    private TransferType transferType;

    /** Description. */
    private String description;

    /** Transfer date. */
    private LocalDateTime transferDate;
}
