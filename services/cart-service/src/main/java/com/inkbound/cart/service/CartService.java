
package com.inkbound.cart.service;

import com.inkbound.cart.model.Cart;
import com.inkbound.cart.model.CartItem;
import com.inkbound.cart.model.CartStatus;
import com.inkbound.cart.exception.CartItemNotFoundException;
import com.inkbound.cart.repository.CartItemRepository;
import com.inkbound.cart.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public Cart getCart(UUID customerId) {
        return getOrCreateActiveCart(customerId);
    }

    @Transactional
    public Cart addItem(
            UUID customerId,
            UUID productId,
            int quantity
    ) {
        validateCustomerId(customerId);
        validateProductId(productId);
        validateQuantity(quantity);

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
        validateCustomerId(customerId);
        validateProductId(productId);
        validateQuantity(quantity);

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
        validateCustomerId(customerId);
        validateProductId(productId);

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
        validateCustomerId(customerId);

        Cart cart = getOrCreateActiveCart(customerId);
        cart.clearItems();

        return cartRepository.save(cart);
    }

    private Cart getOrCreateActiveCart(UUID customerId) {
        validateCustomerId(customerId);

        return cartRepository
                .findByCustomerIdAndStatus(
                        customerId,
                        CartStatus.ACTIVE
                )
                .orElseGet(() ->
                        cartRepository.save(
                                Cart.create(customerId)
                        )
                );
    }

    private void validateCustomerId(UUID customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException(
                    "Customer ID cannot be null"
            );
        }
    }

    private void validateProductId(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException(
                    "Product ID cannot be null"
            );
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }
    }
}
