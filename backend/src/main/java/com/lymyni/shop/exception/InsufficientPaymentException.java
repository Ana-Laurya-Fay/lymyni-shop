package com.lymyni.shop.exception;

// 400: the payment amount doesn't cover the order total. A RuntimeException, so @Transactional rolls back.
public class InsufficientPaymentException extends BadRequestException {
    public InsufficientPaymentException(String message) {
        super(message);
    }
}
