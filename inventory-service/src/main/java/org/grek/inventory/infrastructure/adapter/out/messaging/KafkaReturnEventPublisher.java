package org.grek.inventory.infrastructure.adapter.out.messaging;

import org.grek.inventory.application.ReturnResult;
import org.grek.inventory.application.port.out.ReturnEventPublisher;
import org.grek.inventory.infrastructure.messaging.EventJsonMapper;
import org.grek.inventory.infrastructure.messaging.EventType;
import org.grek.inventory.infrastructure.messaging.StockReturnedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;


@Component
public class KafkaReturnEventPublisher implements ReturnEventPublisher {
    public static final String TOPIC = "inventory.events.v1";
    private static final Logger log = LoggerFactory.getLogger(KafkaReservationEventPublisher.class);
    private final KafkaTemplate<String, String> kafka;
    private final EventJsonMapper jsonMapper;

    public KafkaReturnEventPublisher(KafkaTemplate<String, String> kafka, EventJsonMapper jsonMapper) {
        this.kafka = kafka;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publish(ReturnResult result){
        UUID eventId = UUID.randomUUID();
        Object event = new StockReturnedEvent(eventId, EventType.STOCK_RETURNED,1, Instant.now(),result.productId(),result.returned_quantity());
        log.info("Published {} eventId={} productId={}",event.getClass().getSimpleName(),eventId,result.productId());
        try {
                kafka.send(TOPIC, result.productId().toString(), jsonMapper.write(event)).get(10, TimeUnit.SECONDS);
        }   catch (InterruptedException failure){
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while publishing stock result", failure);
        }   catch ( ExecutionException | TimeoutException failure){
            throw new IllegalStateException("Stock result publication was not confirmed", failure);
        }
    }
}
