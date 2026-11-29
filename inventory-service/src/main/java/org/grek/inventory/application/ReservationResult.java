package org.grek.inventory.application;

import java.util.UUID;

public record ReservationResult(UUID orderId, String productId, int quantity, boolean reserved, String reason) {
}
