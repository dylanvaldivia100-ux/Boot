package com.bank.gateway.util;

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

/**
 * Utilidad JWT del API Gateway para validación de tokens entrantes.
 * Solo valida tokens (no genera), usando la misma clave compartida
 * configurada en el config-server.
 */
@Component
@Slf4j
public class JwtGatewayUtil {

    /** Clave secreta en Base64, compartida con auth-service vía config-server. */
    @Value("${jwt.secret}")
    private String secret;

    /**
     * Construye la clave de verificación HMAC-SHA256.
     * @return SecretKey para verificar firmas
     */
    private SecretKey verifyingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    /**
     * Valida la firma y expiración del token JWT.
     * @param token token JWT del header Authorization
     * @return true si el token es válido y no está expirado
     */
    public boolean validateToken(final String token) {
        try {
            Claims claims = extractClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token inválido en gateway: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extrae todos los claims del token verificando la firma.
     * @param token token JWT
     * @return Claims del payload
     */
    public Claims extractClaims(final String token) {
        return Jwts.parser()
            .verifyWith(verifyingKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    /**
     * Extrae el JTI (JWT ID) para verificar en la blacklist de Redis.
     * @param token token JWT
     * @return JTI único del token
     */
    public String extractJti(final String token) {
        return extractClaims(token).getId();
    }

    /**
     * Extrae el subject (username) del token.
     * @param token token JWT
     * @return nombre de usuario
     */
    public String extractUsername(final String token) {
        return extractClaims(token).getSubject();
    }

    /**
     * Extrae el userId almacenado en los claims.
     * @param token token JWT
     * @return ID del usuario en MongoDB
     */
    public String extractUserId(final String token) {
        return extractClaims(token).get("userId", String.class);
    }

    /**
     * Extrae la lista de roles del token como String separado por comas.
     * Formato listo para propagarse como header X-User-Roles.
     * @param token token JWT
     * @return roles separados por coma (ej. "ROLE_USER,ROLE_ADMIN")
     */
    @SuppressWarnings("unchecked")
    public String extractRolesAsString(final String token) {
        List<String> roles = (List<String>) extractClaims(token).get("roles", List.class);
        if (roles == null || roles.isEmpty()) {
            return "";
        }
        return String.join(",", roles);
    }
}
