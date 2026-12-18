package com.inkbound.order.client.dto;

import java.util.UUID;

public record CartItemResponse(
        UUID productId,
        int quantity
) {}