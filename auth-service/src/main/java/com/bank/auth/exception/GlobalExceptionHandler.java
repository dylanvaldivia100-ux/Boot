package com.bank.auth.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Manejador global de excepciones para el auth-service.
 * Convierte excepciones a respuestas HTTP estructuradas de forma reactiva.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Maneja errores de autenticación (credenciales inválidas, token expirado).
     * @param ex excepción de autenticación
     * @return respuesta 401 con detalle del error
     */
    @ExceptionHandler(AuthException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Mono<Map<String, Object>> handleAuthException(final AuthException ex) {
        log.warn("Error de autenticación: {}", ex.getMessage());
        return Mono.just(buildError(HttpStatus.UNAUTHORIZED, ex.getMessage()));
    }

    /**
     * Maneja errores de argumento inválido (usuario/email duplicado).
     * @param ex excepción de argumento ilegal
     * @return respuesta 409 con detalle del error
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Mono<Map<String, Object>> handleIllegalArgument(
            final IllegalArgumentException ex) {
        log.warn("Conflicto de datos: {}", ex.getMessage());
        return Mono.just(buildError(HttpStatus.CONFLICT, ex.getMessage()));
    }

    /**
     * Maneja errores inesperados del servidor.
     * @param ex excepción genérica
     * @return respuesta 500 con mensaje genérico
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<Map<String, Object>> handleGenericException(final Exception ex) {
        log.error("Error interno en auth-service: {}", ex.getMessage(), ex);
        return Mono.just(buildError(HttpStatus.INTERNAL_SERVER_ERROR,
            "Error interno del servidor"));
    }

    /**
     * Construye el mapa de error estándar para las respuestas.
     * @param status código HTTP
     * @param message mensaje de error
     * @return mapa con campos error, message y timestamp
     */
    private Map<String, Object> buildError(
            final HttpStatus status, final String message) {
        return Map.of(
            "error", status.getReasonPhrase(),
            "message", message,
            "timestamp", LocalDateTime.now().toString(),
            "status", status.value()
        );
    }
}
