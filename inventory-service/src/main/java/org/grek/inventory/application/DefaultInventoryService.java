package org.grek.inventory.application;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.grek.inventory.application.port.in.InventoryService;
import org.grek.inventory.application.port.out.ReservationEventPublisher;
import org.grek.inventory.application.port.out.ReturnEventPublisher;
import org.grek.inventory.application.port.out.StockRepository;
import org.grek.inventory.domain.StockItem;

public class DefaultInventoryService implements InventoryService {
    private final StockRepository stock;
    private final ReservationEventPublisher reservationEvents;
    private final ReturnEventPublisher returnEvents;

    public DefaultInventoryService(StockRepository stock, ReservationEventPublisher reservationEvents, ReturnEventPublisher returnEvents) {
        this.stock = stock;
        this.reservationEvents = reservationEvents;
        this.returnEvents = returnEvents;
    }

    @Override
    public List<StockItem> findAll() { return stock.findAll(); }

    @Override
    public StockItem find(String productId) {
        return stock.find(productId).orElseThrow(() -> new NoSuchElementException("Product not found: " + productId));
    }

    @Override
    public StockItem update(String productId, int quantity) {
        StockItem item = stock.find(productId).orElseGet(() -> new StockItem(productId, quantity));
        item.setAvailableQuantity(quantity);
        stock.save(item);
        return item;
    }

    @Override
    public void reserve(UUID orderId, String productId, int quantity) {
        StockItem item = stock.find(productId).orElse(null);
        if (item == null) {
            reservationEvents.publish(new ReservationResult(orderId, productId, quantity, false, "UNKNOWN_PRODUCT"));
            return;
        }
        if (!item.reserve(quantity)) {
            reservationEvents.publish(new ReservationResult(orderId, productId, quantity, false, "INSUFFICIENT_STOCK"));
            return;
        }
        stock.save(item);
        reservationEvents.publish(new ReservationResult(orderId, productId, quantity, true, null));
    }

    @Override
    public void returnStock(String productId, int quantity) {
        // ZADANIE: wzor to reserve(): pobranie produktu, operacja domenowa, zapis.
        // Uzyj gotowego StockItem.returnQuantity(quantity). Nie publikuj nowego zdarzenia.
        StockItem item = stock.find(productId).orElse(null);
        if(item == null){
            returnEvents.publish(new ReturnResult(productId, quantity, "Nie znaleziono produktu"));
            return;
        }
        if(quantity <=0){
            returnEvents.publish(new ReturnResult(productId, quantity, "Zwrot musi być > 0"));
            return;
        }
        item.returnQuantity(quantity);
        throw new UnsupportedOperationException("Cwiczenie: obsluga zwrotu towaru po OrderCancelled");
    }
}
