package com.lymyni.shop.exception;

// 409: the request conflicts with what's already in the database (e.g. duplicate SKU).
// Extends RuntimeException so Spring rolls back the transaction automatically.
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
