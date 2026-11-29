package com.inkbound.cart.repository;

import com.inkbound.cart.model.Cart;
import com.inkbound.cart.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    List<CartItem> findByCart(Cart cart);

    Optional<CartItem> findByCartAndProductId(
            Cart cart,
            UUID productId
    );

    boolean existsByCartAndProductId(
            Cart cart,
            UUID productId
    );}
