package com.bank.yanki.dto;

import com.bank.yanki.model.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request DTO for Yanki wallet creation. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletRequestDto {

    /** Identification document type: DNI, CEX or PASSPORT. */
    private DocumentType documentType;

    /** Identification document number. */
    private String documentNumber;

    /** Mobile phone number — used as the payment address. */
    private String phoneNumber;

    /** IMEI of the mobile device (one wallet per device). */
    private String imei;

    /** Contact email address. */
    private String email;
}
