package org.grek.inventory.infrastructure.config;

import org.grek.inventory.application.DefaultInventoryService;
import org.grek.inventory.application.port.in.InventoryService;
import org.grek.inventory.application.port.out.StockRepository;
import org.grek.inventory.application.port.out.ReservationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ApplicationConfiguration {
    @Bean
    InventoryService inventoryService(StockRepository store, ReservationEventPublisher events) {
        return new DefaultInventoryService(store, events);
    }
}
