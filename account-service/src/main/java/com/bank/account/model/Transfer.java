package com.bank.account.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Transfer entity recording movements between bank accounts. */
@Document(collection = "transfers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transfer {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Source account ID. */
    private String sourceAccountId;

    /** Destination account ID. */
    private String destinationAccountId;

    /** Transfer amount. */
    private BigDecimal amount;

    /** Transfer type: OWN_ACCOUNT or THIRD_PARTY. */
    private TransferType transferType;

    /** Optional description. */
    private String description;

    /** Transfer date. */
    private LocalDateTime transferDate;
}
