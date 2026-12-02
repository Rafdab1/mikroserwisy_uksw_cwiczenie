package org.grek.inventory.application;

public record ReturnResult(String productId, int returned_quantity, String reason) {
}
