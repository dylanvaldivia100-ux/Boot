package com.bank.auth.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Utilidad para generación y validación de tokens JWT.
 * Genera access tokens (1h) y refresh tokens (7d) con HMAC-SHA256.
 * El JTI (JWT ID) único permite invalidar tokens individuales en Redis.
 */
@Component
@Slf4j
public class JwtUtil {

    /** Clave secreta en Base64 para firmar tokens. */
    @Value("${jwt.secret}")
    private String secret;

    /** Tiempo de expiración del access token en milisegundos (default 1h). */
    @Value("${jwt.access-token-expiration:3600000}")
    private long accessTokenExpiration;

    /** Tiempo de expiración del refresh token en milisegundos (default 7d). */
    @Value("${jwt.refresh-token-expiration:604800000}")
    private long refreshTokenExpiration;

    /**
     * Construye la clave de firma a partir del secreto en Base64.
     * @return SecretKey HMAC-SHA256
     */
    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    /**
     * Genera un access token JWT con los datos del usuario.
     * Claims incluidos: userId, username (subject), roles, jti, iat, exp.
     * @param userId identificador del usuario en MongoDB
     * @param username nombre de usuario
     * @param roles lista de roles del usuario
     * @return token JWT firmado
     */
    public String generateAccessToken(
            final String userId,
            final String username,
            final List<String> roles) {
        return Jwts.builder()
            .id(UUID.randomUUID().toString())
            .subject(username)
            .claim("userId", userId)
            .claim("roles", roles)
            .claim("type", "access")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
            .signWith(signingKey())
            .compact();
    }

    /**
     * Genera un refresh token JWT para renovación del access token.
     * Solo contiene subject y tipo, sin roles ni userId.
     * @param username nombre de usuario
     * @return refresh token JWT firmado
     */
    public String generateRefreshToken(final String username) {
        return Jwts.builder()
            .id(UUID.randomUUID().toString())
            .subject(username)
            .claim("type", "refresh")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
            .signWith(signingKey())
            .compact();
    }

    /**
     * Extrae todos los claims del token sin validar expiración.
     * @param token token JWT
     * @return Claims del payload
     */
    public Claims extractAllClaims(final String token) {
        return Jwts.parser()
            .verifyWith(signingKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    /**
     * Extrae el subject (username) del token.
     * @param token token JWT
     * @return nombre de usuario
     */
    public String extractUsername(final String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Extrae el JTI (JWT ID) único del token para blacklisting.
     * @param token token JWT
     * @return JTI del token
     */
    public String extractJti(final String token) {
        return extractAllClaims(token).getId();
    }

    /**
     * Extrae el userId del token.
     * @param token token JWT
     * @return ID del usuario
     */
    public String extractUserId(final String token) {
        return extractAllClaims(token).get("userId", String.class);
    }

    /**
     * Extrae los roles del token.
     * @param token token JWT
     * @return lista de roles
     */
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(final String token) {
        return (List<String>) extractAllClaims(token).get("roles", List.class);
    }

    /**
     * Verifica si el token ha expirado.
     * @param token token JWT
     * @return true si está expirado
     */
    public boolean isTokenExpired(final String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    /**
     * Calcula los milisegundos restantes de validez del token.
     * Útil para configurar el TTL del blacklist en Redis.
     * @param token token JWT
     * @return milisegundos hasta expiración (0 si ya expiró)
     */
    public long getRemainingValidity(final String token) {
        long expiration = extractAllClaims(token).getExpiration().getTime();
        long remaining = expiration - System.currentTimeMillis();
        return Math.max(remaining, 0L);
    }

    /**
     * Valida la firma y expiración del token.
     * @param token token JWT
     * @return true si el token es válido
     */
    public boolean validateToken(final String token) {
        try {
            Claims claims = extractAllClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token inválido: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Retorna el tiempo de expiración del access token configurado.
     * @return milisegundos de validez del access token
     */
    public long getAccessTokenExpiration() {
        return accessTokenExpiration;
    }

    /**
     * Retorna el tiempo de expiración del refresh token configurado.
     * @return milisegundos de validez del refresh token
     */
    public long getRefreshTokenExpiration() {
        return refreshTokenExpiration;
    }
}
