package com.bank.customer.dto;

import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO for customer creation and update requests. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerRequestDto {

    /** Full name. */
    private String name;

    /** Document type: DNI, RUC, PASSPORT. */
    private String documentType;

    /** Document number. */
    private String documentNumber;

    /** Email address. */
    private String email;

    /** Phone number. */
    private String phone;

    /** Physical address. */
    private String address;

    /** Customer type: PERSONAL or BUSINESS. */
    private CustomerType customerType;

    /** Customer sub-profile: STANDARD, VIP or PYME. */
    private CustomerProfile customerProfile;

    /** Business name required for BUSINESS customers. */
    private String businessName;
}
