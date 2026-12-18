package com.inkbound.cart.service;

import com.inkbound.cart.exception.CartItemNotFoundException;
import com.inkbound.cart.model.Cart;
import com.inkbound.cart.model.CartItem;
import com.inkbound.cart.model.CartStatus;
import com.inkbound.cart.repository.CartItemRepository;
import com.inkbound.cart.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CartPersistenceService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CartPersistenceService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public Cart addItem(
            UUID customerId,
            UUID productId,
            int quantity) {

        Cart cart = getOrCreateActiveCart(customerId);

        var existingItem = cartItemRepository
                .findByCartAndProductId(cart, productId);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();

            int updatedQuantity = Math.addExact(
                    item.getQuantity(),
                    quantity
            );

            item.updateQuantity(updatedQuantity);
        } else {
            CartItem item = CartItem.create(productId, quantity);
            cart.addItem(item);
        }

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart updateItem(
            UUID customerId,
            UUID productId,
            int quantity
    ) {
        Cart cart = getOrCreateActiveCart(customerId);

        CartItem item = cartItemRepository
                .findByCartAndProductId(cart, productId)
                .orElseThrow(() ->
                        new CartItemNotFoundException(productId)
                );

        item.updateQuantity(quantity);

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeItem(
            UUID customerId,
            UUID productId
    ) {
        Cart cart = getOrCreateActiveCart(customerId);

        CartItem item = cartItemRepository
                .findByCartAndProductId(cart, productId)
                .orElseThrow(() ->
                        new CartItemNotFoundException(productId)
                );

        cart.removeItem(item);

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart clearCart(UUID customerId) {

        Cart cart = getOrCreateActiveCart(customerId);
        cart.clearItems();

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart getCart(UUID customerId){
        return getOrCreateActiveCart(customerId);
    }

    private Cart getOrCreateActiveCart(UUID customerId) {
        return cartRepository
                .findByCustomerIdAndCartStatus(
                        customerId,
                        CartStatus.ACTIVE
                )
                .orElseGet(() ->
                        cartRepository.save(
                                Cart.create(customerId)
                        )
                );
    }

}