package org.grek.orders.application.port.out;

import org.grek.orders.domain.CustomerOrder;

public interface OrderEventPublisher {
    void orderPlaced(CustomerOrder order);
    void orderCancelled(CustomerOrder order);
}
