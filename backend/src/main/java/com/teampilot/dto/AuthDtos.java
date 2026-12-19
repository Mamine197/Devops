package com.teampilot.dto;

import com.teampilot.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record UserDto(
            Long id,
            String name,
            String email,
            Role role,
            boolean active
    ) {}

    public record LoginResponse(
            String token,
            UserDto user
    ) {}
}
