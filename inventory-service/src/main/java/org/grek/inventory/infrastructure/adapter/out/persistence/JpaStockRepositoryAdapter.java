package org.grek.inventory.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import org.grek.inventory.application.port.out.StockRepository;
import org.grek.inventory.domain.StockItem;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class JpaStockRepositoryAdapter implements StockRepository {
    private final SpringDataStockRepository repository;

    public JpaStockRepositoryAdapter(SpringDataStockRepository repository) { this.repository = repository; }

    @Override
    public List<StockItem> findAll() {
        return repository.findAll(Sort.by("productId")).stream().map(StockEntity::toDomain).toList();
    }

    @Override
    public Optional<StockItem> find(String productId) {
        return repository.findById(productId).map(StockEntity::toDomain);
    }

    @Override
    public void save(StockItem item) {
        StockEntity entity = repository.findById(item.getProductId()).orElseGet(StockEntity::new);
        entity.updateFrom(item);
        repository.save(entity);
    }
}
