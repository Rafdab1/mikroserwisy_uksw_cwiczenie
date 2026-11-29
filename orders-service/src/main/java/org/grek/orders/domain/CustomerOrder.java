package org.grek.orders.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class CustomerOrder {
    private final UUID id;
    private final String productId;
    private final int quantity;
    private OrderStatus status;
    private final Instant createdAt;

    public CustomerOrder(String productId, int quantity) {
        this(UUID.randomUUID(), productId, quantity, OrderStatus.PENDING, Instant.now());
    }

    public CustomerOrder(UUID id, String productId, int quantity, OrderStatus status, Instant createdAt) {
        if (productId == null || productId.isBlank() || productId.length() > 80 || quantity <= 0) {
            throw new IllegalArgumentException("A product and a positive quantity are required");
        }
        this.id = Objects.requireNonNull(id);
        this.productId = productId;
        this.quantity = quantity;
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public UUID getId() { return id; }
    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public void applyReservation(String productId, int quantity, boolean reserved) {
        if (!this.productId.equals(productId) || this.quantity != quantity) {
            throw new IllegalArgumentException("Stock result does not match the order");
        }
        OrderStatus target = reserved ? OrderStatus.CONFIRMED : OrderStatus.REJECTED;
        if (status == target || (status == OrderStatus.CANCELLED && reserved)) {
            return;
        }
        if (status != OrderStatus.PENDING) {
            throw new IllegalArgumentException("Conflicting result for a completed order: " + id);
        }
        status = target;
    }

    public void cancel() {
        if (status != OrderStatus.CONFIRMED) {
            throw new OrderStateException("Only a confirmed order can be cancelled");
        }
        status = OrderStatus.CANCELLED;
    }
}
