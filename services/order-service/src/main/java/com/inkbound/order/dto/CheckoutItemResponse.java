package com.inkbound.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CheckoutItemResponse(
        UUID productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {}