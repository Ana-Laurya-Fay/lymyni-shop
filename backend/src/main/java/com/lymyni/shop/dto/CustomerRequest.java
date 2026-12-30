package com.lymyni.shop.dto;

import jakarta.validation.constraints.*;

// username + password are required when creating a customer (it creates their login),
// and ignored when updating.
public record CustomerRequest(
        @NotBlank(message = "First name is required.")
        @Size(max = 50, message = "First name must be 50 characters or less.")
        String firstName,

        @NotBlank(message = "Last name is required.")
        @Size(max = 50, message = "Last name must be 50 characters or less.")
        String lastName,

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        @Size(max = 254)
        String email,

        @Pattern(regexp = "^[0-9+()\\- ]{7,20}$", message = "Enter a valid phone number.")
        String phone,

        @Size(min = 3, max = 50, message = "Username must be 3 to 50 characters.")
        String username,

        @Size(min = 8, max = 100, message = "Password must be at least 8 characters.")
        String password
) {}
