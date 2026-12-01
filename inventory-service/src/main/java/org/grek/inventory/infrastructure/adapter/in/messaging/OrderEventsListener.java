package org.grek.inventory.infrastructure.adapter.in.messaging;

import org.grek.inventory.infrastructure.messaging.EventJsonMapper;
import org.grek.inventory.infrastructure.messaging.OrderPlacedEvent;
import org.grek.inventory.application.port.in.InventoryService;
import org.springframework.stereotype.Component;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;

@Component
public class OrderEventsListener {
    private static final Logger log = LoggerFactory.getLogger(OrderEventsListener.class);
    private final EventJsonMapper jsonMapper;
    private final InventoryService inventory;

    public OrderEventsListener(EventJsonMapper jsonMapper, InventoryService inventory) {
        this.jsonMapper = jsonMapper;
        this.inventory = inventory;
    }

    @KafkaListener(topics = "orders.events.v1")
    public void onMessage(ConsumerRecord<String, String> record) {
        OrderPlacedEvent order = jsonMapper.read(record.value(), OrderPlacedEvent.class);
        inventory.reserve(order.orderId(), order.productId(), order.quantity());
        log.info("Handled OrderPlaced eventId={} orderId={} partition={} offset={}",
                order.eventId(), order.orderId(), record.partition(), record.offset());
    }
}
