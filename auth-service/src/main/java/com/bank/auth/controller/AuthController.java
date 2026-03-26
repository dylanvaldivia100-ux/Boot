package com.bank.auth.controller;

import com.bank.auth.dto.AuthResponseDto;
import com.bank.auth.dto.LoginRequestDto;
import com.bank.auth.dto.RefreshTokenRequestDto;
import com.bank.auth.dto.RegisterRequestDto;
import com.bank.auth.dto.RegisterResponseDto;
import com.bank.auth.service.AuthService;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador reactivo para el flujo de autenticación y autorización JWT.
 * Expone endpoints de registro, login, logout y renovación de tokens.
 * Usa RxJava3 (Single) como tipo de retorno reactivo.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Flujo JWT: registro, login, logout y refresh")
public class AuthController {

    /** Servicio de autenticación. */
    private final AuthService authService;

    /**
     * Registra un nuevo usuario en el sistema bancario.
     * Publica evento USER_REGISTERED a Kafka.
     * @param request datos de registro
     * @return Single con datos del usuario creado
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registro de nuevo usuario")
    public Single<RegisterResponseDto> register(
            @RequestBody final RegisterRequestDto request) {
        log.debug("POST /api/v1/auth/register username={}", request.getUsername());
        return authService.register(request);
    }

    /**
     * Autentica al usuario y devuelve par de tokens JWT.
     * Almacena refresh token en Redis y publica USER_LOGGED_IN a Kafka.
     * @param request credenciales de autenticación
     * @return Single con access token, refresh token y metadatos
     */
    @PostMapping("/login")
    @Operation(summary = "Inicio de sesión, retorna access y refresh token")
    public Single<AuthResponseDto> login(
            @RequestBody final LoginRequestDto request) {
        log.debug("POST /api/v1/auth/login username={}", request.getUsername());
        return authService.login(request);
    }

    /**
     * Cierra la sesión del usuario invalidando el access token en Redis.
     * Elimina el refresh token del caché y publica USER_LOGGED_OUT a Kafka.
     * @param authorizationHeader header Authorization con "Bearer {token}"
     * @return Single con mensaje de confirmación
     */
    @PostMapping("/logout")
    @Operation(summary = "Cierre de sesión, invalida el access token",
               security = @SecurityRequirement(name = "bearerAuth"))
    public Single<String> logout(
            @RequestHeader("Authorization") final String authorizationHeader) {
        log.debug("POST /api/v1/auth/logout");
        String token = extractBearerToken(authorizationHeader);
        return authService.logout(token);
    }

    /**
     * Renueva el access token usando un refresh token vigente.
     * No invalida el refresh token, lo mantiene hasta su expiración natural.
     * @param request request con el refresh token
     * @return Single con nuevo access token y mismo refresh token
     */
    @PostMapping("/refresh")
    @Operation(summary = "Renovación de access token usando refresh token")
    public Single<AuthResponseDto> refresh(
            @RequestBody final RefreshTokenRequestDto request) {
        log.debug("POST /api/v1/auth/refresh");
        return authService.refreshToken(request);
    }

    /**
     * Extrae el token Bearer del header Authorization.
     * @param header valor completo del header Authorization
     * @return token JWT sin el prefijo "Bearer "
     */
    private String extractBearerToken(final String header) {
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return header;
    }
}
