package org.grek.inventory.infrastructure.adapter.out.messaging;

import org.grek.inventory.infrastructure.messaging.EventJsonMapper;
import org.grek.inventory.infrastructure.messaging.EventType;
import org.grek.inventory.infrastructure.messaging.StockRejectedEvent;
import org.grek.inventory.infrastructure.messaging.StockReservedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.time.Instant;
import java.util.UUID;
import org.grek.inventory.application.ReservationResult;
import org.grek.inventory.application.port.out.ReservationEventPublisher;

@Component
public class KafkaReservationEventPublisher implements ReservationEventPublisher {
    public static final String TOPIC = "inventory.events.v1";
    private static final Logger log = LoggerFactory.getLogger(KafkaReservationEventPublisher.class);
    private final KafkaTemplate<String, String> kafka;
    private final EventJsonMapper jsonMapper;

    public KafkaReservationEventPublisher(KafkaTemplate<String, String> kafka, EventJsonMapper jsonMapper) {
        this.kafka = kafka;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publish(ReservationResult result) {
        UUID eventId = UUID.randomUUID();
        Object event = result.reserved()
                ? new StockReservedEvent(eventId, EventType.STOCK_RESERVED, 1, Instant.now(),
                        result.orderId(), result.productId(), result.quantity())
                : new StockRejectedEvent(eventId, EventType.STOCK_REJECTED, 1, Instant.now(),
                        result.orderId(), result.productId(), result.quantity(), result.reason());
        try {
            kafka.send(TOPIC, result.orderId().toString(), jsonMapper.write(event)).get(10, TimeUnit.SECONDS);
            log.info("Published {} eventId={} orderId={}", event.getClass().getSimpleName(), eventId, result.orderId());
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing stock result", failure);
        } catch (ExecutionException | TimeoutException failure) {
            throw new IllegalStateException("Stock result publication was not confirmed", failure);
        }
    }
}
