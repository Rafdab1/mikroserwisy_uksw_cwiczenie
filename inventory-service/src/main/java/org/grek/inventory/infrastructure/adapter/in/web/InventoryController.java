package org.grek.inventory.infrastructure.adapter.in.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.NoSuchElementException;
import org.grek.inventory.application.port.in.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/inventory")
@Tag(name = "Magazyn", description = "Przygotowanie produktów i odczyt dostępnych ilości")
public class InventoryController {
    private final InventoryService inventory;

    public InventoryController(InventoryService inventory) { this.inventory = inventory; }

    @GetMapping
    @Operation(summary = "Wyświetl produkty", description = "Zwraca bieżący stan magazynowy wszystkich produktów.")
    public List<StockResponse> list() { return inventory.findAll().stream().map(StockResponse::from).toList(); }

    @GetMapping("/{productId}")
    @Operation(summary = "Odczytaj stan produktu", description = "Użyj po rezerwacji lub anulowaniu zamówienia, "
            + "aby sprawdzić zmianę liczby dostępnych sztuk.")
    public StockResponse find(
            @Parameter(description = "Identyfikator produktu", example = "BOOK-1") @PathVariable String productId) {
        return StockResponse.from(inventory.find(productId));
    }

    @PutMapping("/{productId}")
    @Operation(summary = "Ustaw stan produktu", description = "Przygotowuje zapas do ćwiczenia. "
            + "Ustaw BOOK-1 na 10 sztuk przed złożeniem nowego zamówienia. Podana ilość zastępuje bieżący stan.")
    public StockResponse update(
                                @Parameter(description = "Identyfikator produktu", example = "BOOK-1")
                                @PathVariable @Size(min = 1, max = 80) String productId,
                                @Valid @RequestBody UpdateStockRequest request) {
        return StockResponse.from(inventory.update(productId, request.availableQuantity()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail notFound(NoSuchElementException failure) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, failure.getMessage());
    }
}
