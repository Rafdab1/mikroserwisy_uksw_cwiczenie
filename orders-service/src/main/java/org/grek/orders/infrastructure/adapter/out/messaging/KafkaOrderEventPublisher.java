package org.grek.orders.infrastructure.adapter.out.messaging;

import org.grek.orders.infrastructure.messaging.EventJsonMapper;
import org.grek.orders.infrastructure.messaging.OrderCancelledEvent;
import org.grek.orders.infrastructure.messaging.OrderPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.UUID;
import org.grek.orders.application.port.out.OrderEventPublisher;
import org.grek.orders.domain.CustomerOrder;

@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {
    public static final String TOPIC = "orders.events.v1";
    private static final Logger log = LoggerFactory.getLogger(KafkaOrderEventPublisher.class);
    private final KafkaTemplate<String, String> kafka;
    private final EventJsonMapper jsonMapper;

    public KafkaOrderEventPublisher(KafkaTemplate<String, String> kafka, EventJsonMapper jsonMapper) {
        this.kafka = kafka;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void orderPlaced(CustomerOrder order) {
        OrderPlacedEvent event = OrderPlacedEvent.from(order);
        send(TOPIC, event.orderId(), event.eventId(), event);
    }

    @Override
    public void orderCancelled(CustomerOrder order) {
        OrderCancelledEvent event = OrderCancelledEvent.from(order);
        send("orders.cancelled.v1", event.orderId(), event.eventId(), event);
    }

    private void send(String topic, UUID orderId, UUID eventId, Object event) {
        try {
            kafka.send(topic, orderId.toString(), jsonMapper.write(event)).get(10, TimeUnit.SECONDS);
            log.info("Published {} eventId={} orderId={} topic={}", event.getClass().getSimpleName(),
                    eventId, orderId, topic);
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing order event", failure);
        } catch (ExecutionException | TimeoutException failure) {
            throw new IllegalStateException("Order event publication was not confirmed", failure);
        }
    }
}
