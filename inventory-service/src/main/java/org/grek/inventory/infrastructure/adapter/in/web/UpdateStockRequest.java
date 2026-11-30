package org.grek.inventory.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateStockRequest(
        @Schema(description = "Docelowa liczba dostępnych sztuk produktu", example = "10")
        @NotNull @PositiveOrZero Integer availableQuantity) {
}
