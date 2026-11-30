package org.grek.orders.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record CreateOrderRequest(
        @Schema(description = "Identyfikator zamawianego produktu", example = "BOOK-1")
        @NotBlank @Size(max = 80) String productId,
        @Schema(description = "Liczba zamawianych sztuk", example = "2")
        @Positive int quantity) {
}
