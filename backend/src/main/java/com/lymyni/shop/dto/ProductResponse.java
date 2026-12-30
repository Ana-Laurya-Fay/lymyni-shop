package com.lymyni.shop.dto;

import com.lymyni.shop.model.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// What the API sends back: no JPA entity is exposed directly
public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer quantity,
        String status,
        String level,
        LocalDateTime startsAt,
        Long vendorId,
        String vendorName,
        Long categoryId,
        String categoryName
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(), p.getSku(), p.getName(), p.getDescription(),
                p.getPrice(), p.getQuantity(), p.getStatus(),
                p.getLevel(), p.getStartsAt(),
                p.getVendor().getId(), p.getVendor().getName(),
                p.getCategory().getId(), p.getCategory().getName());
    }
}
