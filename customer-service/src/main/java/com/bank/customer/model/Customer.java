package com.bank.customer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/** Customer entity representing a personal or business bank customer. */
@Document(collection = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    /** MongoDB generated identifier. */
    @Id
    private String id;

    /** Full legal name. */
    private String name;

    /** Document type: DNI, RUC, PASSPORT. */
    private String documentType;

    /** Unique document number. */
    @Indexed(unique = true)
    private String documentNumber;

    /** Contact email. */
    private String email;

    /** Phone number. */
    private String phone;

    /** Physical address. */
    private String address;

    /** Customer type: PERSONAL or BUSINESS. */
    private CustomerType customerType;

    /** Customer sub-profile: STANDARD, VIP or PYME. */
    private CustomerProfile customerProfile;

    /** Status: ACTIVE or INACTIVE. */
    private String status;

    /** Company name, required for BUSINESS customers. */
    private String businessName;

    /** Record creation timestamp. */
    private LocalDateTime createdAt;

    /** Record last update timestamp. */
    private LocalDateTime updatedAt;
}
