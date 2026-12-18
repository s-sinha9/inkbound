package com.inkbound.order.service;

import com.inkbound.order.client.CartClient;
import com.inkbound.order.client.ProductClient;
import com.inkbound.order.client.dto.CartResponse;
import com.inkbound.order.client.dto.CartItemResponse;
import com.inkbound.order.client.dto.ProductResponse;
import com.inkbound.order.dto.CheckoutItemResponse;
import com.inkbound.order.dto.CheckoutSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CheckoutService {

    private final CartClient cartClient;
    private final ProductClient productClient;

    public CheckoutService(
            CartClient cartClient,
            ProductClient productClient
    ) {
        this.cartClient = cartClient;
        this.productClient = productClient;
    }

    public CartResponse getCartForCheckout(UUID customerId) {

        CartResponse cart = cartClient.getCart(customerId);

        if (cart == null) {
            throw new IllegalStateException("Cart service returned an empty response");
        }

        if (!customerId.equals(cart.customerId())) {
            throw new IllegalStateException(
                    "Cart does not belong to the requested customer"
            );
        }

        if (cart.items() == null || cart.items().isEmpty()) {
            throw new IllegalArgumentException("Cannot checkout with an empty cart");
        }

        return cart;
    }

    public CheckoutSummaryResponse prepareCheckout(UUID customerId) {

        CartResponse cart = getCartForCheckout(customerId);

        List<CheckoutItemResponse> checkoutItems = new ArrayList<>();

        for (CartItemResponse cartItem : cart.items()) {

            ProductResponse product = getProductDetails(cartItem.productId());

            CheckoutItemResponse checkoutItem =
                    createCheckoutItem(cartItem, product);

            checkoutItems.add(checkoutItem);
        }

        BigDecimal totalAmount = calculateTotal(checkoutItems);

        return new CheckoutSummaryResponse(
                customerId,
                List.copyOf(checkoutItems),
                totalAmount
        );
    }

    private ProductResponse getProductDetails(UUID productId) {

        try {
            ProductResponse product = productClient.getProductById(productId);

            if (product == null) {
                throw new IllegalStateException(
                        "Product service returned an empty response for " + productId
                );
            }

            return product;

        } catch (HttpClientErrorException.NotFound ex) {
            throw new IllegalArgumentException(
                    "Product is no longer available: " + productId, ex
            );

        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Unable to retrieve product details: " + productId, ex
            );
        }
    }

    private CheckoutItemResponse createCheckoutItem(
            CartItemResponse cartItem,
            ProductResponse product
    ) {

        if (cartItem.quantity() <= 0) {
            throw new IllegalStateException(
                    "Invalid quantity for product: " + cartItem.productId()
            );
        }

        if (product.price() == null || product.price().signum() < 0) {
            throw new IllegalStateException(
                    "Invalid price for product: " + product.id()
            );
        }

        if (!cartItem.productId().equals(product.id())) {
            throw new IllegalStateException(
                    "Product service returned unexpected product details"
            );
        }

        BigDecimal subtotal = product.price()
                .multiply(BigDecimal.valueOf(cartItem.quantity()));

        return new CheckoutItemResponse(
                product.id(),
                product.name(),
                cartItem.quantity(),
                product.price(),
                subtotal
        );
    }

    private BigDecimal calculateTotal(List<CheckoutItemResponse> items) {

        return items.stream()
                .map(CheckoutItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}