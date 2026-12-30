package com.lymyni.shop.exception;

// 400: the request breaks a business rule (e.g. a class without a start date)
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
