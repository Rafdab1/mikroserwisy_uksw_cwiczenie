package org.grek.orders.application;

import java.util.UUID;

public class OrderPublicationException extends RuntimeException {
    private final UUID orderId;

    public OrderPublicationException(UUID orderId, Throwable cause) {
        super("Order was saved, but Kafka publication was not confirmed", cause);
        this.orderId = orderId;
    }

    public UUID getOrderId() { return orderId; }
}
