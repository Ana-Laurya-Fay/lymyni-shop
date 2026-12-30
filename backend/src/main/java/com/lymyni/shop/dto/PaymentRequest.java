package com.lymyni.shop.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

// Payment details sent with an order. Which fields matter depends on the method:
// CREDIT_CARD uses the card fields, BANK uses the bank fields.
public record PaymentRequest(
        @NotBlank(message = "Payment method is required.")
        @Pattern(regexp = "CREDIT_CARD|BANK", message = "Payment method must be CREDIT_CARD or BANK.")
        String method,

        @NotNull(message = "Payment amount is required.")
        @Positive(message = "Payment amount must be greater than 0.")
        @Digits(integer = 10, fraction = 2, message = "Payment amount can have at most 2 decimals.")
        BigDecimal amount,

        // Credit card fields
        String cardNumber,   // e.g. 4242424242424242
        String cardExpiry,   // MM/YY, e.g. 08/28
        String cardCvv,      // 3 digits

        // Bank fields (Canadian format)
        String institutionNumber, // 3 digits
        String transitNumber,     // 5 digits
        String accountNumber      // 7 to 12 digits
) {}
