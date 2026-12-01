package com.inkbound.cart.client.dto;

import com.inkbound.cart.model.Category;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductServiceResponse(
        UUID id,
        String name,
        BigDecimal price,
        Category category,
        String description) {

}
