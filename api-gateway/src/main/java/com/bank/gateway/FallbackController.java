package com.bank.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Controlador de fallback del API Gateway.
 * Devuelve respuestas de degradación cuando un servicio está inaccesible
 * o el Circuit Breaker está en estado OPEN.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    /**
     * Fallback para el auth-service.
     * @return respuesta de servicio no disponible
     */
    @RequestMapping("/auth")
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Mono<Map<String, Object>> authFallback() {
        return buildFallback("auth-service",
            "El servicio de autenticación no está disponible temporalmente.");
    }

    /**
     * Fallback para el customer-service.
     * @return respuesta de servicio no disponible
     */
    @RequestMapping("/customer")
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Mono<Map<String, Object>> customerFallback() {
        return buildFallback("customer-service",
            "El servicio de clientes no está disponible temporalmente.");
    }

    /**
     * Fallback para el account-service.
     * @return respuesta de servicio no disponible
     */
    @RequestMapping("/account")
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Mono<Map<String, Object>> accountFallback() {
        return buildFallback("account-service",
            "El servicio de cuentas no está disponible temporalmente.");
    }

    /**
     * Fallback para el credit-service.
     * @return respuesta de servicio no disponible
     */
    @RequestMapping("/credit")
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Mono<Map<String, Object>> creditFallback() {
        return buildFallback("credit-service",
            "El servicio de créditos no está disponible temporalmente.");
    }

    /**
     * Fallback para el credit-card-service.
     * @return respuesta de servicio no disponible
     */
    @RequestMapping("/credit-card")
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Mono<Map<String, Object>> creditCardFallback() {
        return buildFallback("credit-card-service",
            "El servicio de tarjetas de crédito no está disponible temporalmente.");
    }

    /**
     * Construye el mapa de respuesta de fallback estándar.
     * @param service nombre del servicio caído
     * @param message mensaje descriptivo para el cliente
     * @return Mono con mapa de error
     */
    private Mono<Map<String, Object>> buildFallback(
            final String service, final String message) {
        return Mono.just(Map.of(
            "service", service,
            "status", "SERVICE_UNAVAILABLE",
            "message", message,
            "timestamp", LocalDateTime.now().toString()
        ));
    }
}
