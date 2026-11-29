package org.grek.inventory.infrastructure.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.NoSuchElementException;
import org.grek.inventory.application.port.in.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventory;

    public InventoryController(InventoryService inventory) { this.inventory = inventory; }

    @GetMapping
    public List<StockResponse> list() { return inventory.findAll().stream().map(StockResponse::from).toList(); }

    @GetMapping("/{productId}")
    public StockResponse find(@PathVariable String productId) { return StockResponse.from(inventory.find(productId)); }

    @PutMapping("/{productId}")
    public StockResponse update(@PathVariable @Size(min = 1, max = 80) String productId,
                                @Valid @RequestBody UpdateStockRequest request) {
        return StockResponse.from(inventory.update(productId, request.availableQuantity()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail notFound(NoSuchElementException failure) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, failure.getMessage());
    }
}
