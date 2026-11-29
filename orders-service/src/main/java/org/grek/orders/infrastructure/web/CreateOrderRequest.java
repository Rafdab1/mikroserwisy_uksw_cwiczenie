package org.grek.orders.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(@NotBlank @Size(max = 80) String productId, @Positive int quantity) {
}
