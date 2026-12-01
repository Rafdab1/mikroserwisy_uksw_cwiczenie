package org.grek.orders.infrastructure.adapter.in.messaging;

import org.grek.orders.infrastructure.messaging.EventJsonMapper;
import org.grek.orders.infrastructure.messaging.EventType;
import org.grek.orders.infrastructure.messaging.StockRejectedEvent;
import org.grek.orders.infrastructure.messaging.StockReservedEvent;
import org.grek.orders.application.port.in.OrderService;
import org.springframework.stereotype.Component;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;

@Component
public class InventoryEventsListener {
    private static final Logger log = LoggerFactory.getLogger(InventoryEventsListener.class);
    private final EventJsonMapper jsonMapper;
    private final OrderService orders;

    public InventoryEventsListener(EventJsonMapper jsonMapper, OrderService orders) {
        this.jsonMapper = jsonMapper;
        this.orders = orders;
    }

    @KafkaListener(topics = "inventory.events.v1")
    public void onMessage(ConsumerRecord<String, String> record) {
        EventType type = jsonMapper.eventType(record.value());
        switch (type) {
            case STOCK_RESERVED -> {
                StockReservedEvent event = jsonMapper.read(record.value(), StockReservedEvent.class);
                orders.applyStockResult(event.orderId(), event.productId(), event.quantity(), true);
                log.info("Applied StockReserved eventId={} orderId={}", event.eventId(), event.orderId());
            }
            case STOCK_REJECTED -> {
                StockRejectedEvent event = jsonMapper.read(record.value(), StockRejectedEvent.class);
                orders.applyStockResult(event.orderId(), event.productId(), event.quantity(), false);
                log.info("Applied StockRejected eventId={} orderId={} reason={}", event.eventId(), event.orderId(), event.reason());
            }
            default -> throw new IllegalArgumentException("Unsupported inventory event: " + type);
        }
    }
}
