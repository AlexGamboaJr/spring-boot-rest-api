package com.alexgamboa.api.dto;

public record UserResponse(
        Long id,
        String name,
        String email,
        String role
) {
}
