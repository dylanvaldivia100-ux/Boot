package com.bank.auth.service;

import com.bank.auth.dto.AuthResponseDto;
import com.bank.auth.dto.LoginRequestDto;
import com.bank.auth.dto.RefreshTokenRequestDto;
import com.bank.auth.dto.RegisterRequestDto;
import com.bank.auth.dto.RegisterResponseDto;
import io.reactivex.rxjava3.core.Single;

/**
 * Interfaz del servicio de autenticación y autorización.
 * Define las operaciones de registro, login, logout y renovación de tokens.
 */
public interface AuthService {

    /**
     * Registra un nuevo usuario en el sistema con contraseña BCrypt
     * y publica el evento USER_REGISTERED a Kafka.
     * @param request datos de registro del usuario
     * @return Single con los datos del usuario creado
     */
    Single<RegisterResponseDto> register(RegisterRequestDto request);

    /**
     * Autentica al usuario verificando credenciales y devuelve
     * un par de tokens (access + refresh). Publica USER_LOGGED_IN a Kafka
     * y almacena el refresh token en Redis.
     * @param request credenciales de inicio de sesión
     * @return Single con access token, refresh token y datos del usuario
     */
    Single<AuthResponseDto> login(LoginRequestDto request);

    /**
     * Invalida el access token añadiéndolo a la blacklist de Redis
     * con TTL igual a su tiempo restante de validez.
     * Elimina el refresh token de Redis y publica USER_LOGGED_OUT a Kafka.
     * @param accessToken token Bearer del header Authorization
     * @return Single con mensaje de confirmación de cierre de sesión
     */
    Single<String> logout(String accessToken);

    /**
     * Genera un nuevo access token a partir de un refresh token válido.
     * Verifica que el refresh token no esté en la blacklist de Redis.
     * @param request request con el refresh token vigente
     * @return Single con nuevo access token y mismo refresh token
     */
    Single<AuthResponseDto> refreshToken(RefreshTokenRequestDto request);
}
