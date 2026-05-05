package com.agrotech.api.dto.auth;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}
