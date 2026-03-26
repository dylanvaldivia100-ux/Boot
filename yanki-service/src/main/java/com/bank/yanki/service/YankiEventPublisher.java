package com.bank.yanki.service;

import com.bank.yanki.event.YankiBankOperationRequestEvent;
import com.bank.yanki.event.YankiDebitCardLinkRequestEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes Yanki domain events to Kafka.
 * A Kafka outage never interrupts wallet or payment creation:
 * failures are logged and the operation proceeds with PENDING status.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class YankiEventPublisher {

    /** Generic Kafka template for all Yanki outbound events. */
    private final KafkaTemplate<String, Object> yankiKafkaTemplate;

    /** Topic for debit card link requests (yanki → account-service). */
    @Value("${kafka.topics.yanki-debitcard-link-request:yanki.debitcard.link.request}")
    private String debitCardLinkRequestTopic;

    /** Topic for bank payment operation requests (yanki → account-service). */
    @Value("${kafka.topics.yanki-payment-bank-request:yanki.payment.bank.request}")
    private String paymentBankRequestTopic;

    /**
     * Publishes a debit card link request.
     * Uses walletId as the partition key for ordering per wallet.
     *
     * @param event link request event
     */
    public void publishDebitCardLinkRequest(final YankiDebitCardLinkRequestEvent event) {
        sendEvent(debitCardLinkRequestTopic, event.getWalletId(), event,
                "DEBIT_CARD_LINK_REQUEST");
    }

    /**
     * Publishes a bank account operation request (DEBIT or CREDIT).
     * Uses paymentId as the partition key for ordering per payment.
     *
     * @param event bank operation request event
     */
    public void publishBankOperationRequest(final YankiBankOperationRequestEvent event) {
        sendEvent(paymentBankRequestTopic, event.getPaymentId(), event,
                "BANK_OPERATION_REQUEST[" + event.getOperationType() + "]");
    }

    /**
     * Generic fire-and-forget publish with error swallowing.
     *
     * @param topic     Kafka topic
     * @param key       partition key
     * @param payload   event payload (serialized as JSON)
     * @param eventName human-readable event name for logging
     */
    private void sendEvent(final String topic, final String key,
                           final Object payload, final String eventName) {
        try {
            yankiKafkaTemplate.send(topic, key, payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Failed to publish {} key={}: {}",
                                    eventName, key, ex.getMessage());
                        } else {
                            log.debug("Published {} key={} partition={} offset={}",
                                    eventName, key,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Kafka unavailable — {} not published: {}", eventName, ex.getMessage());
        }
    }
}
