package org.grek.orders.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.grek.orders.domain.CustomerOrder;
import org.grek.orders.domain.OrderStatus;

@Entity
@Table(name = "customer_orders")
class OrderEntity {
    @Id
    private UUID id;
    private String productId;
    private int quantity;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private Instant createdAt;

    protected OrderEntity() { }

    CustomerOrder toDomain() {
        return new CustomerOrder(id, productId, quantity, status, createdAt);
    }

    void updateFrom(CustomerOrder order) {
        id = order.getId();
        productId = order.getProductId();
        quantity = order.getQuantity();
        status = order.getStatus();
        createdAt = order.getCreatedAt();
    }
}
