package com.lymyni.shop.exception;

// 403: logged in, but not allowed to touch THIS record (e.g. a vendor editing another vendor's product)
public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
