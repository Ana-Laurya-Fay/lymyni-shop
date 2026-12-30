package com.lymyni.shop.exception;

// 404: the thing asked for doesn't exist
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " " + id + " not found.");
    }
}
