package org.grek.inventory.infrastructure.config;

import java.util.NoSuchElementException;
import org.grek.inventory.application.port.in.InventoryService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("local")
public class LocalStockData {
    @Bean
    ApplicationRunner seedInventory(InventoryService inventory) {
        return args -> {
            seed(inventory, "BOOK-1", 10);
            seed(inventory, "KEYBOARD-1", 5);
            seed(inventory, "STICKER-1", 0);
        };
    }

    private void seed(InventoryService inventory, String id, int quantity) {
        try {
            inventory.find(id);
        } catch (NoSuchElementException missing) {
            inventory.update(id, quantity);
        }
    }
}
