package com.inkbound.order.exception;

import com.inkbound.order.model.OrderStatus;

public class InvalidOrderStateException extends RuntimeException {

    public InvalidOrderStateException(OrderStatus currentStatus) {
        super("Cannot cancel order with status " + currentStatus);
    }
}
