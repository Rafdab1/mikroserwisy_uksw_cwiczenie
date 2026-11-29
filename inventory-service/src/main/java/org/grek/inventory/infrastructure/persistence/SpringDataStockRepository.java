package org.grek.inventory.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataStockRepository extends JpaRepository<StockEntity, String> {
}
