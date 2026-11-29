package org.grek.inventory.application.port.in;

import java.util.List;
import java.util.UUID;
import org.grek.inventory.domain.StockItem;

public interface InventoryService {
    List<StockItem> findAll();
    StockItem find(String productId);
    StockItem update(String productId, int quantity);
    void reserve(UUID orderId, String productId, int quantity);
    void returnStock(String productId, int quantity);
}
