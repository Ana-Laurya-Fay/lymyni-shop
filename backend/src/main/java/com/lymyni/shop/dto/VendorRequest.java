package com.lymyni.shop.dto;

import jakarta.validation.constraints.*;

// username + password are required when creating a vendor (it creates their login),
// and ignored when updating.
public record VendorRequest(
        @NotBlank(message = "Name is required.")
        @Size(max = 100, message = "Name must be 100 characters or less.")
        String name,

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        @Size(max = 254)
        String email,

        Boolean active,

        @Size(min = 3, max = 50, message = "Username must be 3 to 50 characters.")
        String username,

        @Size(min = 8, max = 100, message = "Password must be at least 8 characters.")
        String password
) {}
