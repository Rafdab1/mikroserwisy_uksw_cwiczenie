package org.grek.inventory.infrastructure.messaging;

import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.UUID;

public record StockReturnedEvent(@NotNull UUID eventId,
                                 @NotNull EventType eventType,
                                 @Min(1) @Max(1) int schemaVersion, @NotNull Instant occurredAt,
                                 @NotBlank @Size(max = 80) String productId,
                                 @Positive int returned_quantity) {
    public StockReturnedEvent{
        if(eventType != EventType.STOCK_RETURNED){
            throw new IllegalArgumentException("Expected StockReturned event type");
        }
    }
}
