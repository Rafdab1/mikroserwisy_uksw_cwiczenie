package org.grek.orders.infrastructure.web;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.grek.orders.application.OrderPublicationException;
import org.grek.orders.application.port.in.OrderService;
import org.grek.orders.domain.OrderStateException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) { this.orders = orders; }

    @PostMapping
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse order = OrderResponse.from(orders.place(request.productId(), request.quantity()));
        return ResponseEntity.created(URI.create("/orders/" + order.id())).body(order);
    }

    @GetMapping("/{id}")
    public OrderResponse find(@PathVariable UUID id) { return OrderResponse.from(orders.find(id)); }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable UUID id) { return OrderResponse.from(orders.cancel(id)); }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail notFound(NoSuchElementException failure) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, failure.getMessage());
    }

    @ExceptionHandler(OrderStateException.class)
    public ProblemDetail invalidState(OrderStateException failure) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, failure.getMessage());
    }

    @ExceptionHandler(OrderPublicationException.class)
    public ResponseEntity<ProblemDetail> publicationFailed(OrderPublicationException failure) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Order saved, but event publication was not confirmed. Check the order before retrying POST.");
        problem.setProperty("orderId", failure.getOrderId());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .location(URI.create("/orders/" + failure.getOrderId())).body(problem);
    }
}
