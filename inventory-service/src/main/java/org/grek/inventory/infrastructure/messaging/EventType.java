package org.grek.inventory.infrastructure.messaging;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EventType {
    ORDER_PLACED("OrderPlaced"),
    ORDER_CANCELLED("OrderCancelled"),
    STOCK_RESERVED("StockReserved"),
    STOCK_REJECTED("StockRejected"),
    STOCK_RETURNED("StockReturned");

    private final String value;

    EventType(String value) { this.value = value; }

    @JsonValue
    public String value() { return value; }

    @JsonCreator
    public static EventType fromValue(String value) {
        for (EventType type : values()) {
            if (type.value.equals(value)) { return type; }
        }
        throw new IllegalArgumentException("Unsupported event type: " + value);
    }
}
