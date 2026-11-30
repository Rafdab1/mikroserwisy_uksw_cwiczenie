package org.grek.orders.infrastructure.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.grek.orders.application.port.out.OrderRepository;
import org.grek.orders.domain.CustomerOrder;
import org.springframework.stereotype.Repository;

@Repository
public class JpaOrderRepositoryAdapter implements OrderRepository {
    private final SpringDataOrderRepository repository;

    public JpaOrderRepositoryAdapter(SpringDataOrderRepository repository) { this.repository = repository; }

    @Override
    public Optional<CustomerOrder> find(UUID id) { return repository.findById(id).map(OrderEntity::toDomain); }

    @Override
    public void save(CustomerOrder order) {
        OrderEntity entity = repository.findById(order.getId()).orElseGet(OrderEntity::new);
        entity.updateFrom(order);
        repository.save(entity);
    }
}
