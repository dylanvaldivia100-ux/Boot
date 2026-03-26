package com.bank.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para solicitud de registro de nuevo usuario.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDto {

    /** Nombre de usuario único para inicio de sesión. */
    private String username;

    /** Correo electrónico único del usuario. */
    private String email;

    /** Contraseña en texto plano (se hashea con BCrypt). */
    private String password;
}
