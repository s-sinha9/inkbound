package com.inkbound.cart.exception;

public class EmptyCartException extends RuntimeException{
    public EmptyCartException() {
        super("Cart is empty");
    }
}
