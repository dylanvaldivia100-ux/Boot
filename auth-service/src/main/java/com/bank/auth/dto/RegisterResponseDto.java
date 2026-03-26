package com.bank.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta tras registro exitoso de usuario.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponseDto {

    /** Identificador único asignado al usuario. */
    private String id;

    /** Nombre de usuario registrado. */
    private String username;

    /** Correo electrónico registrado. */
    private String email;

    /** Roles asignados por defecto. */
    private List<String> roles;

    /** Estado de la cuenta recién creada. */
    private String status;

    /** Fecha y hora de creación. */
    private LocalDateTime createdAt;
}
