package org.grek.inventory.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataStockRepository extends JpaRepository<StockEntity, String> {
}
