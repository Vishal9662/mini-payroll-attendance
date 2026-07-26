package com.payroll.service;

import com.payroll.domain.entity.Attendance;
import com.payroll.domain.entity.Employee;
import com.payroll.domain.enums.AttendanceStatus;
import com.payroll.dto.AttendanceDtos.AttendanceResponse;
import com.payroll.dto.AttendanceDtos.BulkAttendanceRequest;
import com.payroll.dto.AttendanceDtos.MarkAttendanceRequest;
import com.payroll.exception.BusinessException;
import com.payroll.repository.AttendanceRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    public AttendanceService(AttendanceRepository attendanceRepository, EmployeeService employeeService) {
        this.attendanceRepository = attendanceRepository;
        this.employeeService = employeeService;
    }

    @Transactional
    public AttendanceResponse mark(MarkAttendanceRequest request) {
        Employee employee = employeeService.getEntity(request.employeeId());
        BigDecimal overtime = normalizeOvertime(request.overtimeHours(), request.status());

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employee.getId(), request.date())
                .orElseGet(Attendance::new);

        attendance.setEmployee(employee);
        attendance.setAttendanceDate(request.date());
        attendance.setStatus(request.status());
        attendance.setOvertimeHours(overtime);

        return toResponse(attendanceRepository.save(attendance));
    }

    @Transactional
    public List<AttendanceResponse> markBulk(BulkAttendanceRequest request) {
        List<AttendanceResponse> results = new ArrayList<>();
        for (var item : request.records()) {
            results.add(mark(new MarkAttendanceRequest(
                    item.employeeId(),
                    request.date(),
                    item.status(),
                    item.overtimeHours())));
        }
        return results;
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getByEmployee(Long employeeId) {
        employeeService.getEntity(employeeId);
        return attendanceRepository.findByEmployeeIdOrderByAttendanceDateDesc(employeeId).stream()
                .map(this::toResponse)
                .toList();
    }

    private BigDecimal normalizeOvertime(BigDecimal overtimeHours, AttendanceStatus status) {
        BigDecimal value = overtimeHours == null ? BigDecimal.ZERO : overtimeHours;
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Overtime hours cannot be negative");
        }
        if (status == AttendanceStatus.ABSENT && value.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Absent day cannot have overtime hours");
        }
        return value;
    }

    private AttendanceResponse toResponse(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getEmployee().getName(),
                attendance.getAttendanceDate(),
                attendance.getStatus(),
                attendance.getOvertimeHours());
    }
}
