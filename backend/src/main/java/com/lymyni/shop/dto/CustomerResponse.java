package com.lymyni.shop.dto;

import com.lymyni.shop.model.Customer;

public record CustomerResponse(Long id, String firstName, String lastName,
                               String email, String phone, String username) {

    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getFirstName(), c.getLastName(),
                c.getEmail(), c.getPhone(), c.getUser().getUsername());
    }
}
