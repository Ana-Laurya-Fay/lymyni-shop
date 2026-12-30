package com.lymyni.shop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
        // Optional: the order is always placed for the logged-in customer.
        // If sent, it must be their own id (otherwise 403).
        Long customerId,

        @NotEmpty(message = "An order needs at least one item.")
        List<@Valid OrderLineRequest> items,

        @NotNull(message = "Payment is required.")
        @Valid
        PaymentRequest payment
) {}
