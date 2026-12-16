package com.contextiq.user.dto;

import com.contextiq.user.Role;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(@NotNull Role role) {
}