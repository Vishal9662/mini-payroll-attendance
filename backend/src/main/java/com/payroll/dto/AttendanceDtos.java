package com.payroll.dto;

import com.payroll.domain.enums.AttendanceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AttendanceDtos {

    public record MarkAttendanceRequest(
            @NotNull Long employeeId,
            @NotNull LocalDate date,
            @NotNull AttendanceStatus status,
            @DecimalMin("0.0") BigDecimal overtimeHours
    ) {}

    public record BulkAttendanceItem(
            @NotNull Long employeeId,
            @NotNull AttendanceStatus status,
            @DecimalMin("0.0") BigDecimal overtimeHours
    ) {}

    public record BulkAttendanceRequest(
            @NotNull LocalDate date,
            @NotEmpty @Valid List<BulkAttendanceItem> records
    ) {}

    public record AttendanceResponse(
            Long id,
            Long employeeId,
            String employeeName,
            LocalDate date,
            AttendanceStatus status,
            BigDecimal overtimeHours
    ) {}
}
