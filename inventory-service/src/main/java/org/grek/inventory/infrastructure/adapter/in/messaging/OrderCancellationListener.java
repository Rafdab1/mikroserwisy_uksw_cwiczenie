package org.grek.inventory.infrastructure.adapter.in.messaging;

import org.grek.inventory.infrastructure.messaging.EventJsonMapper;
import org.grek.inventory.infrastructure.messaging.OrderCancelledEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.grek.inventory.application.port.in.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Student exercise: react to a cancellation, following OrderEventsListener's example. */
@Component
public class OrderCancellationListener {
    private static final Logger log = LoggerFactory.getLogger(OrderCancellationListener.class);
    private final EventJsonMapper jsonMapper;
    private final InventoryService inventory;

    public OrderCancellationListener(EventJsonMapper jsonMapper, InventoryService inventory) {
        this.jsonMapper = jsonMapper;
        this.inventory = inventory;
    }

    @KafkaListener(topics = "orders.cancelled.v1")
    public void onMessage(ConsumerRecord<String, String> record) {
        OrderCancelledEvent event = jsonMapper.read(record.value(), OrderCancelledEvent.class);
        // ZADANIE: zastap ponizszy komunikat wywolaniem inventory.returnStock z danymi zdarzenia.
        // Wzor reakcji na zdarzenie: OrderEventsListener.onMessage().
        log.info("ZADANIE: odebrano OrderCancelled eventId={} orderId={} productId={} quantity={}; "
                        + "zwrot do magazynu nie jest jeszcze zaimplementowany",
                event.eventId(), event.orderId(), event.productId(), event.quantity());
    }
}
