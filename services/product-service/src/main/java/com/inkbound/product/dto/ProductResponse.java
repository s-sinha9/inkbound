package com.inkbound.product.dto;

import com.inkbound.product.model.Category;

import java.math.BigDecimal;
import java.util.UUID;

public class ProductResponse {
    private UUID id;
    private String name;
    private BigDecimal price;
    private Category category;
    private String description;

    public UUID getId() { return id; }

    public BigDecimal getPrice() { return price; }

    public Category getCategory() { return category; }


    public String getName() { return name; }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
