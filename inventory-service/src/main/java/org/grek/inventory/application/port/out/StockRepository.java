package org.grek.inventory.application.port.out;

import java.util.List;
import java.util.Optional;
import org.grek.inventory.domain.StockItem;

public interface StockRepository {
    List<StockItem> findAll();
    Optional<StockItem> find(String productId);
    void save(StockItem item);
}
