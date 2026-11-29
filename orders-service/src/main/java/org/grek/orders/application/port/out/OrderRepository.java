package org.grek.orders.application.port.out;

import java.util.Optional;
import java.util.UUID;
import org.grek.orders.domain.CustomerOrder;

public interface OrderRepository {
    Optional<CustomerOrder> find(UUID id);
    void save(CustomerOrder order);
}
