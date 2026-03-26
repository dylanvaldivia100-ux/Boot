package com.bank.auth.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Evento de autenticación publicado a Kafka.
 * Representa acciones de registro, login y logout de usuarios.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAuthEvent {

    /** Tipo de evento: USER_REGISTERED, USER_LOGGED_IN, USER_LOGGED_OUT. */
    private String eventType;

    /** Identificador único del usuario. */
    private String userId;

    /** Nombre de usuario involucrado en el evento. */
    private String username;

    /** Dirección IP del cliente (opcional). */
    private String ipAddress;

    /** Marca de tiempo del evento. */
    private LocalDateTime timestamp;

    /**
     * Crea un evento sin dirección IP.
     * @param eventType tipo del evento
     * @param userId ID del usuario
     * @param username nombre de usuario
     * @return instancia del evento
     */
    public static UserAuthEvent of(
            final String eventType,
            final String userId,
            final String username) {
        return UserAuthEvent.builder()
            .eventType(eventType)
            .userId(userId)
            .username(username)
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Crea un evento con dirección IP.
     * @param eventType tipo del evento
     * @param userId ID del usuario
     * @param username nombre de usuario
     * @param ipAddress dirección IP del cliente
     * @return instancia del evento
     */
    public static UserAuthEvent of(
            final String eventType,
            final String userId,
            final String username,
            final String ipAddress) {
        return UserAuthEvent.builder()
            .eventType(eventType)
            .userId(userId)
            .username(username)
            .ipAddress(ipAddress)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
