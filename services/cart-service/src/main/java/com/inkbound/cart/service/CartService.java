
package com.inkbound.cart.service;

import com.inkbound.cart.client.ProductClient;
import com.inkbound.cart.client.dto.ProductServiceResponse;
import com.inkbound.cart.exception.ProductNotFoundException;
import com.inkbound.cart.model.Cart;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.UUID;

@Service
public class CartService {

    private final ProductClient productClient;
    private final CartPersistenceService cartPersistenceService;

    public CartService(
            ProductClient productClient,
            CartPersistenceService cartPersistenceService
    ) {
        this.productClient = productClient;
        this.cartPersistenceService = cartPersistenceService;
    }

    public Cart getCart(UUID customerId) {
        validateCustomerId(customerId);
        return cartPersistenceService.getCart(customerId);
    }

    public Cart addItem(
            UUID customerId,
            UUID productId,
            int quantity
    ) {
        validateCustomerId(customerId);
        validateQuantity(quantity);
        validateProductId(productId);
         return cartPersistenceService.addItem(customerId, productId, quantity);
    }

    public Cart updateItem(
            UUID customerId,
            UUID productId,
            int quantity
    ) {
        validateCustomerId(customerId);
        validateQuantity(quantity);

        return cartPersistenceService.updateItem(customerId,productId,quantity);
    }

    public Cart removeItem(
            UUID customerId,
            UUID productId
    ) {
        validateCustomerId(customerId);

        return cartPersistenceService.removeItem(customerId,productId);

    }

    public Cart clearCart(UUID customerId) {
        validateCustomerId(customerId);
        return cartPersistenceService.clearCart(customerId);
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
        try {
            ProductServiceResponse product =
                    productClient.getProduct(productId);

            if (product == null || product.id() == null) {
                throw new ProductNotFoundException(productId);
            }

        } catch (HttpClientErrorException.NotFound ex) {
            throw new ProductNotFoundException(productId);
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
