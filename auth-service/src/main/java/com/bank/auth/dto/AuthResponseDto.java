package com.bank.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO de respuesta tras autenticación exitosa.
 * Contiene el access token, refresh token y datos básicos del usuario.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDto {

    /** Access token JWT con validez de 1 hora. */
    private String accessToken;

    /** Refresh token JWT con validez de 7 días. */
    private String refreshToken;

    /** Tipo de token, siempre "Bearer". */
    @Builder.Default
    private String tokenType = "Bearer";

    /** Tiempo de expiración del access token en milisegundos. */
    private long expiresIn;

    /** Identificador único del usuario. */
    private String userId;

    /** Nombre de usuario autenticado. */
    private String username;

    /** Roles asignados al usuario. */
    private List<String> roles;
}
