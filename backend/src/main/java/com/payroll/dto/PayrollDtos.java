package com.payroll.dto;

import com.payroll.domain.enums.SalaryType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PayrollDtos {

    public record PayrollRequest(
            @NotNull Long employeeId,
            @NotNull @Min(2000) @Max(2100) Integer year,
            @NotNull @Min(1) @Max(12) Integer month
    ) {}

    public record PayrollBreakdown(
            Long employeeId,
            String employeeName,
            Integer year,
            Integer month,
            SalaryType salaryType,
            BigDecimal salaryAmount,
            long presentDays,
            long absentDays,
            BigDecimal overtimeHours,
            BigDecimal basePay,
            BigDecimal overtimePay,
            BigDecimal totalPay,
            String formula
    ) {}
}
