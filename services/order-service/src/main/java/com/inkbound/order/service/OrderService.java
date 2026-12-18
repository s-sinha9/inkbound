
package com.inkbound.order.service;

import com.inkbound.order.dto.CheckoutItemResponse;
import com.inkbound.order.dto.CheckoutSummaryResponse;
import com.inkbound.order.dto.OrderItemResponse;
import com.inkbound.order.dto.OrderResponse;
import com.inkbound.order.model.Order;
import com.inkbound.order.model.OrderItem;
import com.inkbound.order.model.OrderStatus;
import com.inkbound.order.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createPendingOrder(
            CheckoutSummaryResponse checkoutSummary) {

        validateCheckoutSummary(checkoutSummary);

        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setCustomerId(checkoutSummary.customerId());
        order.setTotalAmount(checkoutSummary.totalAmount());
        order.setStatus(OrderStatus.PAYMENT_PENDING);
        order.setCreatedAt(LocalDateTime.now());

        List<OrderItem> orderItems = checkoutSummary.items()
                .stream()
                .map(item -> createOrderItem(item, order))
                .toList();

        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        return createOrderResponse(savedOrder);
    }

    private OrderItem createOrderItem(
            CheckoutItemResponse checkoutItem,
            Order order) {

        OrderItem item = new OrderItem();

        item.setId(UUID.randomUUID());
        item.setProductId(checkoutItem.productId());
        item.setProductName(checkoutItem.productName());
        item.setPrice(checkoutItem.unitPrice());
        item.setQuantity(checkoutItem.quantity());

        // OrderItem owns the ManyToOne relationship.
        item.setOrder(order);

        return item;
    }

    private void validateCheckoutSummary(CheckoutSummaryResponse summary) {

        if (summary == null || summary.customerId() == null) {
            throw new IllegalArgumentException("Invalid checkout summary");
        }

        if (summary.items() == null || summary.items().isEmpty()) {
            throw new IllegalArgumentException("Cannot create an order without items");
        }

        if (summary.totalAmount() == null) {
            throw new IllegalArgumentException("Order total cannot be null");
        }
    }
    private OrderResponse createOrderResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getProductName(),
                        item.getPrice(),
                        item.getQuantity()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                items
        );
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID customerId, UUID orderId){
        Order order = orderRepository.findByIdAndCustomerId(orderId,customerId)
                .orElseThrow(()-> new RuntimeException("No order found with this id for customer"));

            return createOrderResponse(order);

    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrdersByCustomer(UUID customerId, Pageable pageable){
        Page<Order> orders = orderRepository.findAllByCustomerId(customerId,pageable);
        return orders.map(this::createOrderResponse);

    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId, UUID customerId) {
        Order order = orderRepository.findByIdAndCustomerId(orderId,customerId)
                .orElseThrow(()-> new RuntimeException("Order with this id not found for customer"));

        if (order.getStatus() != OrderStatus.PAYMENT_PENDING) {
            throw new IllegalArgumentException(
                    "Cannot cancel order with status " + order.getStatus()
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

        return createOrderResponse(order);
    }
}
