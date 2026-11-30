package org.grek.orders.infrastructure.adapter.in.web;

import java.time.Instant;
import java.util.UUID;
import org.grek.orders.domain.CustomerOrder;
import org.grek.orders.domain.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

public record OrderResponse(
        @Schema(description = "Identyfikator używany do odczytu i anulowania zamówienia") UUID id,
        String productId,
        int quantity,
        @Schema(description = "Wynik rezerwacji jest aktualizowany po odebraniu zdarzenia z magazynu") OrderStatus status,
        Instant createdAt) {
    static OrderResponse from(CustomerOrder order) {
        return new OrderResponse(order.getId(), order.getProductId(), order.getQuantity(), order.getStatus(), order.getCreatedAt());
    }
}
