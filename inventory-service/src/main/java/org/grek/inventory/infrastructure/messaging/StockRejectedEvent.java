package org.grek.inventory.infrastructure.messaging;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StockRejectedEvent(@NotNull UUID eventId,
                                 @NotNull EventType eventType,
                                 @Min(1) @Max(1) int schemaVersion, @NotNull Instant occurredAt,
                                 @NotNull UUID orderId, @NotBlank @Size(max = 80) String productId,
                                 @Positive int quantity, @NotBlank String reason) {
    public StockRejectedEvent {
        if (eventType != EventType.STOCK_REJECTED) {
            throw new IllegalArgumentException("Expected StockRejected event type");
        }
    }

}
