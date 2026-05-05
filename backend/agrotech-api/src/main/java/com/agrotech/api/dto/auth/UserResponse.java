package com.agrotech.api.dto.auth;

public record UserResponse(
        Long id,
        String name,
        String email,
        String role
) {
}
