package com.inkbound.cart.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
public class Cart {
    @Id
    private UUID id;

    @NotNull
    private UUID customerId;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    @NotNull
    @Enumerated(EnumType.STRING)
    private CartStatus cartStatus;

    protected Cart(){}

    @PrePersist
    public void generateId(){
        if(id==null){
            id= UUID.randomUUID();
        }
    }


    public UUID getId() {
        return id;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public CartStatus getStatus() {
        return cartStatus;
    }

    public void setStatus(CartStatus cartStatus) {
        this.cartStatus = cartStatus;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public static Cart create(UUID customerId) {
        Objects.requireNonNull(customerId, "Customer ID cannot be null");

        Cart cart = new Cart();
        cart.customerId = customerId;
        cart.cartStatus = CartStatus.ACTIVE;

        return cart;
    }

    public void addItem(CartItem item) {
        items.add(item);
        item.setCart(this);
    }
    public void removeItem(CartItem item) {
        if (items.remove(item)) {
            item.setCart(null);
        }
    }

    public void clearItems() {
        for (CartItem item : items) {
            item.setCart(null);
        }

        items.clear();
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }
}
