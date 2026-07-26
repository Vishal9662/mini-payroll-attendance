package com.payroll.dto;

import com.payroll.domain.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record AuthResponse(
            String token,
            Long employeeId,
            String name,
            String email,
            UserRole systemRole
    ) {}
}
