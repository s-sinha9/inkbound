package com.inkbound.cart.dto;

import com.inkbound.cart.model.CartItem;

import java.util.UUID;

public record CartItemResponse(
        UUID productId,
        int quantity
) {
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(
                item.getProductId(),
                item.getQuantity()
        );
    }
}