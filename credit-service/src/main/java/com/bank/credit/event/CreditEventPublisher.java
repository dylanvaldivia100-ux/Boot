package com.bank.credit.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes credit-related domain events to Kafka.
 * Failures do not interrupt the main payment flow.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CreditEventPublisher {

    /** KafkaTemplate for third-party payment events. */
    private final KafkaTemplate<String, ThirdPartyCreditPaymentEvent> kafkaTemplate;

    /** Kafka topic for credit payment events. */
    @Value("${kafka.topics.credit-payment-events:credit.payment.events}")
    private String creditPaymentTopic;

    /**
     * Publishes a third-party credit payment event asynchronously.
     * Uses creditId as partition key to preserve ordering per credit.
     * If Kafka is unavailable, logs a warning without failing the request.
     * @param event the payment event to publish
     */
    public void publishPaymentEvent(final ThirdPartyCreditPaymentEvent event) {
        try {
            kafkaTemplate.send(creditPaymentTopic, event.getCreditId(), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Failed to publish {} event for creditId={}: {}",
                                    event.getEventType(), event.getCreditId(), ex.getMessage());
                        } else {
                            log.debug("Event {} published for creditId={} partition={} offset={}",
                                    event.getEventType(),
                                    event.getCreditId(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Kafka unavailable, event {} not published: {}",
                    event.getEventType(), ex.getMessage());
        }
    }
}