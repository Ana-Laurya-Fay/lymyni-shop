package com.lymyni.shop.exception;

// 409: not enough stock or class spots. A RuntimeException, so @Transactional rolls back.
public class InsufficientInventoryException extends ConflictException {
    public InsufficientInventoryException(String message) {
        super(message);
    }
}
