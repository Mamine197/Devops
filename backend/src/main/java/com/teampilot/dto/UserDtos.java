package com.teampilot.dto;

import com.teampilot.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UserDtos {
    public record CreateUserRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Size(min = 6, max = 100) String password,
            @NotNull Role role
    ) {}

    public record UpdateUserRequest(
            @NotBlank @Size(max = 120) String name,
            @NotNull Role role,
            Boolean active
    ) {}
}
