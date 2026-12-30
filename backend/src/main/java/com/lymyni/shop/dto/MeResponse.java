package com.lymyni.shop.dto;

// Who is logged in. React calls this right after login to know what to show.
public record MeResponse(String username, String role, Long customerId, Long vendorId) {}
