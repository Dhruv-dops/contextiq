package com.contextiq.dto;
import com.contextiq.entity.UserEntity;
import com.contextiq.user.Role;

public record UserResponse(Long id, String fullName, String email, Role role) {
    public static UserResponse from(UserEntity u){
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole());
    }
}
