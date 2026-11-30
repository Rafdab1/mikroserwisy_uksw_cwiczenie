package org.grek.inventory.infrastructure.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.grek.inventory.domain.StockItem;

@Entity
@Table(name = "stock_item")
class StockEntity {
    @Id
    private String productId;
    private int availableQuantity;

    protected StockEntity() { }

    StockItem toDomain() { return new StockItem(productId, availableQuantity); }

    void updateFrom(StockItem item) {
        productId = item.getProductId();
        availableQuantity = item.getAvailableQuantity();
    }
}
