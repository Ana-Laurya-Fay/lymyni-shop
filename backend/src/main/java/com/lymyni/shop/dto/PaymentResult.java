package com.lymyni.shop.dto;

// What a payment implementation reports back to the order service
public record PaymentResult(String method, String reference, String orderStatus) {}
