
package com.inkbound.service;

import com.inkbound.config.CurrentUserService;
import com.inkbound.dto.OrderResponse;
import com.inkbound.exception.OutOfStockException;
import com.inkbound.model.*;
import com.inkbound.repository.CartItemRepository;
import com.inkbound.repository.CartRepository;
import com.inkbound.repository.CustomerRepository;
import com.inkbound.repository.OrderRepository;
import com.inkbound.repository.ProductRepository;
import com.inkbound.security.CustomPrincipal;

import com.inkbound.service.order.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @MockitoBean
    private CurrentUserService currentUserService;

    @Test
    void shouldRollbackInventoryWhenOneProductIsOutOfStock() {

        UUID customerId = UUID.randomUUID();
        Customer customer = createCustomer(customerId);

        mockCurrentUser(customer);

        Product notebook = createProduct(
                "Notebook", 20, Category.NOTEBOOK);

        Product pen = createProduct(
                "Pen", 5, Category.PEN);

        Product marker = createProduct(
                "Marker", 1, Category.MARKER);

        Cart cart = createCart(customer);

        addCartItem(cart, notebook, 2);
        addCartItem(cart, pen, 3);
        addCartItem(cart, marker, 4);

        long initialOrderCount = orderRepository.count();

        assertThrows(
                OutOfStockException.class,
                () -> orderService.createPendingOrder()
        );

        assertEquals(20, getStock(notebook.getId()));
        assertEquals(5, getStock(pen.getId()));
        assertEquals(1, getStock(marker.getId()));

        assertEquals(
                initialOrderCount,
                orderRepository.count()
        );
    }

    @Test
    void shouldCreatePendingOrderAndReserveInventory() {

        UUID customerId = UUID.randomUUID();
        Customer customer = createCustomer(customerId);

        mockCurrentUser(customer);

        Product notebook = createProduct(
                "Notebook", 20, Category.NOTEBOOK);

        Product pen = createProduct(
                "Pen", 10, Category.PEN);

        Cart cart = createCart(customer);

        addCartItem(cart, notebook, 2);
        addCartItem(cart, pen, 3);

        long initialOrderCount = orderRepository.count();

        OrderResponse response = orderService.createPendingOrder();

        // Verify order response
        assertNotNull(response);

        assertEquals(
                OrderStatus.PAYMENT_PENDING,
                response.status()
        );

        assertEquals(
                new BigDecimal("500.00"),
                response.totalAmount()
        );

        assertEquals(2, response.items().size());

        // Verify inventory deduction
        assertEquals(18, getStock(notebook.getId()));
        assertEquals(7, getStock(pen.getId()));

        // Verify order persistence
        assertEquals(
                initialOrderCount + 1,
                orderRepository.count()
        );
    }

    private Customer createCustomer(UUID customerId) {

        Customer customer = new Customer();

        customer.setId(customerId);
        customer.setName("Test Customer");
        customer.setEmail(
                "test-" + customerId + "@inkbound.com"
        );
        customer.setPasswordHash("test-hash");

        return customerRepository.save(customer);
    }

    private void mockCurrentUser(Customer customer) {

        when(currentUserService.getCurrentUser())
                .thenReturn(
                        new CustomPrincipal(
                                customer.getEmail(),
                                "ROLE_CUSTOMER",
                                customer.getId()
                        )
                );
    }

    private Product createProduct(
            String name,
            int stock,
            Category category) {

        Product product = new Product(UUID.randomUUID());

        product.setName(name);
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(stock);
        product.setCategory(category);

        return productRepository.save(product);
    }

    private Cart createCart(Customer customer) {

        Cart cart = new Cart();

        cart.setId(UUID.randomUUID());
        cart.setCustomer(customer);
        cart.setItems(new ArrayList<>());

        return cartRepository.save(cart);
    }

    private void addCartItem(
            Cart cart,
            Product product,
            int quantity) {

        CartItem item = new CartItem();

        item.setId(UUID.randomUUID());
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);

        cartItemRepository.save(item);
        cart.getItems().add(item);
    }

    private int getStock(UUID productId) {

        return productRepository.findById(productId)
                .orElseThrow()
                .getStock();
    }
}
