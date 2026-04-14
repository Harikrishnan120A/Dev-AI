package com.devmind.tracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 60, message = "Username length must be between 3 and 60")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        String email
) {
}
