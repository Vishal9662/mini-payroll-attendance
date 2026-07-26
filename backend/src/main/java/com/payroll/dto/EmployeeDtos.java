package com.payroll.dto;

import com.payroll.domain.enums.SalaryType;
import com.payroll.domain.enums.UserRole;
import com.payroll.domain.enums.WorkMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class EmployeeDtos {

    public record CreateEmployeeRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 6, max = 72) String password,
            @NotNull WorkMode role,
            @NotNull SalaryType salaryType,
            @NotNull @DecimalMin("0.01") BigDecimal salaryAmount,
            UserRole systemRole
    ) {}

    public record EmployeeResponse(
            Long id,
            String name,
            String email,
            WorkMode role,
            SalaryType salaryType,
            BigDecimal salaryAmount,
            UserRole systemRole
    ) {}
}
