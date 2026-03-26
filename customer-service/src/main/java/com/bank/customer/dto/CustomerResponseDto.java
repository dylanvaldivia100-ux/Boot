package com.bank.customer.dto;

import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/** DTO returned in customer responses. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponseDto {

    /** Customer identifier. */
    private String id;

    /** Full name. */
    private String name;

    /** Document type. */
    private String documentType;

    /** Document number. */
    private String documentNumber;

    /** Email address. */
    private String email;

    /** Phone number. */
    private String phone;

    /** Physical address. */
    private String address;

    /** Customer type. */
    private CustomerType customerType;

    /** Customer sub-profile. */
    private CustomerProfile customerProfile;

    /** Account status. */
    private String status;

    /** Business name. */
    private String businessName;

    /** Creation timestamp. */
    private LocalDateTime createdAt;

    /** Last update timestamp. */
    private LocalDateTime updatedAt;
}
