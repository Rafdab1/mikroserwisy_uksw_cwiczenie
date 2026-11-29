package org.grek.orders.infrastructure.config;

import org.grek.orders.application.DefaultOrderService;
import org.grek.orders.application.port.in.OrderService;
import org.grek.orders.application.port.out.OrderRepository;
import org.grek.orders.application.port.out.OrderEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ApplicationConfiguration {
    @Bean
    OrderService orderService(OrderRepository store, OrderEventPublisher events) {
        return new DefaultOrderService(store, events);
    }
}
