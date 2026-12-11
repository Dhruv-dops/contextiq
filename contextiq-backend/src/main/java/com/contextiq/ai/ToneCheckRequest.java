package com.contextiq.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ToneCheckRequest(
        @NotBlank @Size(max = 5000) String text
) {}