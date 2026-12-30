package com.lymyni.shop.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// What the client sends to create or update a product. Validated on arrival (@Valid).
public record ProductRequest(
        @NotNull(message = "Vendor is required.")
        Long vendorId,

        @NotNull(message = "Category is required.")
        Long categoryId,

        @NotBlank(message = "SKU is required.")
        @Size(max = 50, message = "SKU must be 50 characters or less.")
        String sku,

        @NotBlank(message = "Name is required.")
        @Size(min = 2, max = 100, message = "Name must be 2 to 100 characters.")
        String name,

        @Size(max = 500, message = "Description must be 500 characters or less.")
        String description,

        @NotNull(message = "Price is required.")
        @Positive(message = "Price must be greater than 0.")
        @Digits(integer = 8, fraction = 2, message = "Price can have at most 2 decimals.")
        BigDecimal price,

        @NotNull(message = "Quantity is required.")
        @PositiveOrZero(message = "Quantity must be 0 or more.")
        Integer quantity,

        @Pattern(regexp = "BEGINNER|INTERMEDIATE|ADVANCED",
                 message = "Level must be BEGINNER, INTERMEDIATE or ADVANCED.")
        String level,

        @Future(message = "A class must start in the future.")
        LocalDateTime startsAt
) {}
