package org.grek.orders.infrastructure.messaging;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.grek.orders.domain.CustomerOrder;

public record OrderCancelledEvent(@NotNull UUID eventId, @NotNull EventType eventType,
                             @Min(1) @Max(1) int schemaVersion, @NotNull Instant occurredAt,
                             @NotNull UUID orderId, @NotBlank @Size(max = 80) String productId, @Positive int quantity) {
    public OrderCancelledEvent {
        if (eventType != EventType.ORDER_CANCELLED) {
            throw new IllegalArgumentException("Expected OrderCancelled event type");
        }
    }

    public static OrderCancelledEvent from(CustomerOrder order) {
        return new OrderCancelledEvent(UUID.randomUUID(), EventType.ORDER_CANCELLED, 1, Instant.now(),
                order.getId(), order.getProductId(), order.getQuantity());
    }
}
