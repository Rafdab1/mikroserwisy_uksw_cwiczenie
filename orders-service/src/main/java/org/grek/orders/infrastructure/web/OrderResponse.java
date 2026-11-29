package org.grek.orders.infrastructure.web;

import java.time.Instant;
import java.util.UUID;
import org.grek.orders.domain.CustomerOrder;
import org.grek.orders.domain.OrderStatus;

public record OrderResponse(UUID id, String productId, int quantity, OrderStatus status, Instant createdAt) {
    static OrderResponse from(CustomerOrder order) {
        return new OrderResponse(order.getId(), order.getProductId(), order.getQuantity(), order.getStatus(), order.getCreatedAt());
    }
}
