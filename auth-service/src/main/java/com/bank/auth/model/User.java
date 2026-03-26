package com.bank.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad Usuario para autenticación y autorización.
 * Almacena credenciales con contraseña hasheada con BCrypt.
 */
@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /** Identificador único del usuario. */
    @Id
    private String id;

    /** Nombre de usuario único para inicio de sesión. */
    @Indexed(unique = true)
    private String username;

    /** Email único del usuario. */
    @Indexed(unique = true)
    private String email;

    /** Contraseña hasheada con BCrypt. */
    private String password;

    /** Roles asignados al usuario. */
    private List<Role> roles;

    /** Estado de la cuenta: ACTIVE, INACTIVE. */
    private String status;

    /** Fecha de creación del registro. */
    private LocalDateTime createdAt;

    /** Fecha de última actualización. */
    private LocalDateTime updatedAt;
}
