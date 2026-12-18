package com.inkbound.cart.dto;

import com.inkbound.cart.model.Cart;
import com.inkbound.cart.model.CartStatus;

import java.util.List;
import java.util.UUID;

public record CartResponse(
        UUID cartId,
        UUID customerId,
        CartStatus status,
        List<CartItemResponse> items
) {
    public static CartResponse from(Cart cart) {
        List<CartItemResponse> items = cart.getItems()
                .stream()
                .map(CartItemResponse::from)
                .toList();

        return new CartResponse(
                cart.getId(),
                cart.getCustomerId(),
                cart.getStatus(),
                items
        );
    }
}