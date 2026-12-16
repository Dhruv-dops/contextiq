package com.contextiq.user.dto;

import com.contextiq.user.UserEntity;

import java.time.Instant;

public record AdminUserResponse(Long id, String fullName, String email, String role,
                                boolean enabled, Instant createdAt) {

    public static AdminUserResponse from(UserEntity u) {
        return new AdminUserResponse(u.getId(), u.getFullName(), u.getEmail(),
                u.getRole().name(), u.isEnabled(), u.getCreatedAt());
    }
}