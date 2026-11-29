package com.inkbound.cart.controller;

import com.inkbound.cart.dto.AddCartItemRequest;
import com.inkbound.cart.dto.CartResponse;
import com.inkbound.cart.dto.UpdateCartItemRequest;
import com.inkbound.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @RequestHeader("X-Customer-Id") UUID customerId
    ) {
        return ResponseEntity.ok(
                CartResponse.from(cartService.getCart(customerId))
        );
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @RequestHeader("X-Customer-Id") UUID customerId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return ResponseEntity.ok(
                CartResponse.from(
                        cartService.addItem(
                                customerId,
                                request.getProductId(),
                                request.getQuantity()
                        )
                )
        );
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateItem(
            @RequestHeader("X-Customer-Id") UUID customerId,
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return ResponseEntity.ok(
                CartResponse.from(
                        cartService.updateItem(
                                customerId,
                                productId,
                                request.quantity()
                        )
                )
        );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(
            @RequestHeader("X-Customer-Id") UUID customerId,
            @PathVariable UUID productId
    ) {
        return ResponseEntity.ok(
                CartResponse.from(
                        cartService.removeItem(customerId, productId)
                )
        );
    }

    @DeleteMapping("/items")
    public ResponseEntity<CartResponse> clearCart(
            @RequestHeader("X-Customer-Id") UUID customerId
    ) {
        return ResponseEntity.ok(
                CartResponse.from(cartService.clearCart(customerId))
        );
    }
}