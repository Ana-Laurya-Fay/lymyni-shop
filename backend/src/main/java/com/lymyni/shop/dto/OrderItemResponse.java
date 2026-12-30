package com.lymyni.shop.dto;

import com.lymyni.shop.model.OrderItem;
import java.math.BigDecimal;

public record OrderItemResponse(Long productId, String sku, String name,
                                Integer quantity, BigDecimal unitPrice, BigDecimal lineTotal) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getProduct().getId(), item.getProduct().getSku(), item.getProduct().getName(),
                item.getQuantity(), item.getUnitPrice(),
                item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
    }
}
