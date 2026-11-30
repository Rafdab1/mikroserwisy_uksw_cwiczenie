package org.grek.orders.infrastructure.config;

import org.grek.orders.application.OrderService;
import org.grek.orders.application.port.out.OrderRepository;
import org.grek.orders.application.port.out.OrderEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfiguration {
    @Bean
    org.grek.orders.application.port.in.OrderService orderService(OrderRepository store, OrderEventPublisher events) {
        return new OrderService(store, events);
    }
}
