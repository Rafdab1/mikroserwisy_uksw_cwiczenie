package org.grek.inventory.infrastructure.web;

import org.grek.inventory.domain.StockItem;

public record StockResponse(String productId, int availableQuantity) {
    static StockResponse from(StockItem item) {
        return new StockResponse(item.getProductId(), item.getAvailableQuantity());
    }
}
