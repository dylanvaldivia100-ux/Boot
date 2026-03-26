package com.bank.gateway.filter;

import com.bank.gateway.util.JwtGatewayUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Filtro global JWT para el API Gateway.
 * Intercepta todas las peticiones e intercepta los que requieren autenticación:
 * 1. Extrae el Bearer token del header Authorization.
 * 2. Verifica la firma y expiración del token (sin llamada REST al auth-service).
 * 3. Consulta Redis para verificar que el token no esté en la blacklist.
 * 4. Propaga userId, username y roles como headers internos hacia los microservicios.
 *
 * Las rutas públicas (auth, actuator) se excluyen del filtro.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    /** Prefijo Redis para tokens revocados (blacklist). */
    private static final String BLACKLIST_PREFIX = "auth:blacklist:";

    /** Rutas públicas que no requieren autenticación JWT. */
    private static final List<String> PUBLIC_PATHS = List.of(
        "/api/v1/auth/login",
        "/api/v1/auth/register",
        "/api/v1/auth/refresh",
        "/fallback",
        "/actuator"
    );

    /** Utilidad JWT del gateway para validación de tokens. */
    private final JwtGatewayUtil jwtGatewayUtil;

    /** Template reactivo de Redis para consultar la blacklist. */
    private final ReactiveStringRedisTemplate redisTemplate;

    /**
     * Orden de ejecución del filtro: -1 para ejecutarse antes que los filtros de Gateway.
     * @return prioridad del filtro
     */
    @Override
    public int getOrder() {
        return -1;
    }

    /**
     * Lógica principal del filtro JWT.
     * Evalúa si la ruta es pública, extrae y valida el token,
     * consulta la blacklist en Redis y propaga los datos del usuario.
     * @param exchange el intercambio HTTP reactivo
     * @param chain cadena de filtros del gateway
     * @return Mono de Void
     */
    @Override
    public Mono<Void> filter(
            final ServerWebExchange exchange,
            final GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (isPublicPath(path)) {
            log.debug("Ruta pública, sin validación JWT: {}", path);
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest()
            .getHeaders()
            .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Petición sin Authorization header a ruta protegida: {}", path);
            return unauthorized(exchange.getResponse(),
                "Authorization header requerido");
        }

        String token = authHeader.substring(7);

        if (!jwtGatewayUtil.validateToken(token)) {
            log.warn("Token JWT inválido o expirado en ruta: {}", path);
            return unauthorized(exchange.getResponse(), "Token inválido o expirado");
        }

        String jti = jwtGatewayUtil.extractJti(token);

        return redisTemplate.hasKey(BLACKLIST_PREFIX + jti)
            .flatMap(isBlacklisted -> {
                if (Boolean.TRUE.equals(isBlacklisted)) {
                    log.warn("Token revocado (blacklist) JTI={}", jti);
                    return unauthorized(exchange.getResponse(), "Token revocado");
                }
                return propagateUserHeaders(exchange, chain, token);
            });
    }

    /**
     * Añade los headers del usuario autenticado a la petición downstream.
     * Los microservicios reciben X-User-Id, X-User-Name y X-User-Roles
     * sin necesidad de validar el JWT nuevamente.
     * @param exchange el intercambio HTTP
     * @param chain cadena de filtros
     * @param token token JWT válido
     * @return Mono de Void
     */
    private Mono<Void> propagateUserHeaders(
            final ServerWebExchange exchange,
            final GatewayFilterChain chain,
            final String token) {
        String userId = jwtGatewayUtil.extractUserId(token);
        String username = jwtGatewayUtil.extractUsername(token);
        String roles = jwtGatewayUtil.extractRolesAsString(token);

        log.debug("JWT válido para usuario={} roles={}", username, roles);

        ServerHttpRequest mutatedRequest = exchange.getRequest()
            .mutate()
            .header("X-User-Id", userId)
            .header("X-User-Name", username)
            .header("X-User-Roles", roles)
            .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    /**
     * Determina si la ruta es pública (no requiere JWT).
     * @param path ruta de la petición
     * @return true si la ruta es pública
     */
    private boolean isPublicPath(final String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    /**
     * Escribe una respuesta HTTP 401 con mensaje de error en JSON.
     * @param response respuesta HTTP del gateway
     * @param message mensaje descriptivo del error
     * @return Mono de Void
     */
    private Mono<Void> unauthorized(
            final ServerHttpResponse response,
            final String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = String.format(
            "{\"error\":\"Unauthorized\",\"message\":\"%s\",\"status\":401}", message);
        DataBuffer buffer = response.bufferFactory()
            .wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
