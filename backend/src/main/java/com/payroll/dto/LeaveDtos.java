package com.payroll.dto;

import com.payroll.domain.enums.LeaveStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class LeaveDtos {

    public record ApplyLeaveRequest(
            @NotNull Long employeeId,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotBlank @Size(max = 500) String reason
    ) {}

    public record ReviewLeaveRequest(
            @NotNull LeaveStatus status,
            @Size(max = 500) String reviewComment
    ) {}

    public record LeaveResponse(
            Long id,
            Long employeeId,
            String employeeName,
            LocalDate startDate,
            LocalDate endDate,
            String reason,
            LeaveStatus status,
            String reviewComment,
            Long reviewedById,
            String reviewedByName
    ) {}
}
