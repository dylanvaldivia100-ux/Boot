package com.bank.account.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes debit card domain events to Kafka.
 * Kafka unavailability does not interrupt card or payment operations.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DebitCardEventPublisher {

    /** KafkaTemplate for debit card events. */
    private final KafkaTemplate<String, DebitCardEvent> kafkaTemplate;

    /** Kafka topic for debit card events. */
    @Value("${kafka.topics.debit-card-events:debit.card.events}")
    private String debitCardTopic;

    /**
     * Publishes a debit card event asynchronously.
     * Uses cardId as partition key to preserve ordering per card.
     * @param event the debit card event to publish
     */
    public void publish(final DebitCardEvent event) {
        try {
            kafkaTemplate.send(debitCardTopic, event.getCardId(), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Failed to publish {} for cardId={}: {}",
                                    event.getEventType(), event.getCardId(), ex.getMessage());
                        } else {
                            log.debug("Event {} published for cardId={} partition={} offset={}",
                                    event.getEventType(),
                                    event.getCardId(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Kafka unavailable, {} event not published: {}",
                    event.getEventType(), ex.getMessage());
        }
    }
}