package com.lymyni.shop.dto;

import jakarta.validation.constraints.*;

public record OrderLineRequest(
        @NotNull(message = "Product is required.")
        Long productId,

        @NotNull(message = "Quantity is required.")
        @Min(value = 1, message = "Quantity must be at least 1.")
        @Max(value = 50, message = "Quantity can't be more than 50.")
        Integer quantity
) {}
