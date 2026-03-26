package com.bank.auth.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Componente publicador de eventos de autenticación a Kafka.
 * Utiliza arquitectura orientada a eventos para desacoplar el auth-service
 * de otros microservicios del sistema bancario.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthEventPublisher {

    /** KafkaTemplate para envío de eventos de autenticación. */
    private final KafkaTemplate<String, UserAuthEvent> kafkaTemplate;

    /** Nombre del topic de eventos de autenticación. */
    @Value("${kafka.topics.auth-events:auth.events}")
    private String authEventsTopic;

    /**
     * Publica un evento de autenticación al topic de Kafka de forma asíncrona.
     * Usa el userId como clave de partición para garantizar orden por usuario.
     * @param event evento de autenticación a publicar
     */
    public void publishAuthEvent(final UserAuthEvent event) {
        String key = event.getUserId() != null ? event.getUserId() : event.getUsername();
        CompletableFuture<SendResult<String, UserAuthEvent>> future =
            kafkaTemplate.send(authEventsTopic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Error publicando evento {} para usuario {}: {}",
                    event.getEventType(), event.getUsername(), ex.getMessage());
            } else {
                log.debug("Evento {} publicado para usuario {} en partition {} offset {}",
                    event.getEventType(),
                    event.getUsername(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            }
        });
    }
}
