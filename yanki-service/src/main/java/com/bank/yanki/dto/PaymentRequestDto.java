package com.bank.yanki.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Request DTO for sending a Yanki wallet payment. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequestDto {

    /** Sender's mobile phone number. */
    private String senderPhone;

    /** Receiver's mobile phone number. */
    private String receiverPhone;

    /** Amount to transfer. Must be greater than zero. */
    private BigDecimal amount;

    /** Optional payment description or reference. */
    private String description;
}
