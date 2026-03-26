package com.bank.auth.config;

import com.bank.auth.event.UserAuthEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuración del productor Kafka para publicar eventos de autenticación.
 * Los eventos se serializan como JSON y se envían al topic de autenticación.
 */
@Configuration
public class KafkaProducerConfig {

    /** URL del broker Kafka. */
    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    /**
     * Fábrica de productores Kafka con serialización JSON.
     * @return ProducerFactory configurado
     */
    @Bean
    public ProducerFactory<String, UserAuthEvent> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        props.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(props);
    }

    /**
     * KafkaTemplate para envío de eventos de autenticación.
     * @return KafkaTemplate configurado
     */
    @Bean
    public KafkaTemplate<String, UserAuthEvent> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
