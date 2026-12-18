package com.inkbound.order.controller;

import com.inkbound.order.dto.CheckoutSummaryResponse;
import com.inkbound.order.dto.OrderResponse;
import com.inkbound.order.service.CheckoutService;
import com.inkbound.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequestMapping("/me/orders")
@RestController
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final CheckoutService checkoutService;

    public OrderController(OrderService orderService, CheckoutService checkoutService) {
        this.orderService = orderService;
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestHeader("X-Customer-Id") UUID customerId) {

        CheckoutSummaryResponse checkoutSummary =
                checkoutService.prepareCheckout(customerId);

        log.info("Checkout prepared. Total: {}, Items: {}",
                checkoutSummary.totalAmount(),
                checkoutSummary.items().size());


        OrderResponse orderResponse =
                orderService.createPendingOrder(checkoutSummary);

        log.info("Order created. Status: {}, Total: {}",
                orderResponse.status(),
                orderResponse.totalAmount());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderResponse);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrderById(@RequestHeader("X-Customer-Id") UUID customerId, @PathVariable UUID orderId) {
        return orderService.getOrderById(customerId, orderId);
    }

    @GetMapping()
    public Page<OrderResponse> getAllOrders(@RequestHeader("X-Customer-Id") UUID customerId,
                                            @PageableDefault(size = 10) Pageable pageable) {
        return orderService.getAllOrdersByCustomer(customerId, pageable);
    }

    @PatchMapping("/{orderId}/cancel")
    public OrderResponse cancelOrderById(@RequestHeader("X-Customer-Id") UUID customerId, @PathVariable UUID orderId) {
        return orderService.cancelOrder(orderId,customerId);
    }

}
