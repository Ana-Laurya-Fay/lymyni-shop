package com.lymyni.shop.dto;

import com.lymyni.shop.model.Vendor;

public record VendorResponse(Long id, String name, String email, Boolean active, String username) {

    public static VendorResponse from(Vendor v) {
        return new VendorResponse(v.getId(), v.getName(), v.getEmail(), v.getActive(),
                v.getUser().getUsername());
    }
}
