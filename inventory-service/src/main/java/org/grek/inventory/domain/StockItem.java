package org.grek.inventory.domain;

public class StockItem {
    private final String productId;
    private int availableQuantity;

    public StockItem(String productId, int availableQuantity) {
        if (productId == null || productId.isBlank() || productId.length() > 80) {
            throw new IllegalArgumentException("A product identifier is required");
        }
        this.productId = productId;
        setAvailableQuantity(availableQuantity);
    }

    public String getProductId() { return productId; }
    public int getAvailableQuantity() { return availableQuantity; }

    public void setAvailableQuantity(int quantity) {
        if (quantity < 0) { throw new IllegalArgumentException("Stock must not be negative"); }
        availableQuantity = quantity;
    }

    public boolean reserve(int quantity) {
        requirePositive(quantity);
        if (availableQuantity < quantity) { return false; }
        availableQuantity -= quantity;
        return true;
    }

    // Ready domain operation for the OrderCancelledEvent exercise.
    public void returnQuantity(int quantity) {
        requirePositive(quantity);
        availableQuantity = Math.addExact(availableQuantity, quantity);
    }

    private void requirePositive(int quantity) {
        if (quantity <= 0) { throw new IllegalArgumentException("Quantity must be positive"); }
    }
}
