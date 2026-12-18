package com.inkbound.order.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CheckoutSummaryResponse(
        UUID customerId,
        List<CheckoutItemResponse> items,
        BigDecimal totalAmount
) {}