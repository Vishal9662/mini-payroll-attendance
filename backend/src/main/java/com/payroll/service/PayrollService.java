package com.payroll.service;

import com.payroll.config.AppProperties;
import com.payroll.domain.entity.Employee;
import com.payroll.domain.enums.AttendanceStatus;
import com.payroll.domain.enums.SalaryType;
import com.payroll.dto.PayrollDtos.PayrollBreakdown;
import com.payroll.repository.AttendanceRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayrollService {

    private final EmployeeService employeeService;
    private final AttendanceRepository attendanceRepository;
    private final AppProperties appProperties;

    public PayrollService(
            EmployeeService employeeService,
            AttendanceRepository attendanceRepository,
            AppProperties appProperties) {
        this.employeeService = employeeService;
        this.attendanceRepository = attendanceRepository;
        this.appProperties = appProperties;
    }

    @Transactional(readOnly = true)
    public PayrollBreakdown calculate(Long employeeId, int year, int month) {
        Employee employee = employeeService.getEntity(employeeId);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        long presentDays = attendanceRepository.countByEmployeeAndStatusBetween(
                employeeId, AttendanceStatus.PRESENT, start, end);
        long absentDays = attendanceRepository.countByEmployeeAndStatusBetween(
                employeeId, AttendanceStatus.ABSENT, start, end);
        BigDecimal overtimeHours = attendanceRepository.sumOvertimeHours(employeeId, start, end);

        int daysInMonth = appProperties.getPayroll().getDaysInMonth();
        BigDecimal overtimeMultiplier = BigDecimal.valueOf(appProperties.getPayroll().getOvertimeMultiplier());

        BigDecimal dailyRate;
        String formula;
        if (employee.getSalaryType() == SalaryType.MONTHLY) {
            dailyRate = employee.getSalaryAmount()
                    .divide(BigDecimal.valueOf(daysInMonth), 4, RoundingMode.HALF_UP);
            formula = "(Monthly Salary / " + daysInMonth + ") x Present Days + Overtime";
        } else {
            dailyRate = employee.getSalaryAmount();
            formula = "Daily Wage x Present Days + Overtime";
        }

        BigDecimal basePay = dailyRate
                .multiply(BigDecimal.valueOf(presentDays))
                .setScale(2, RoundingMode.HALF_UP);

        // Hourly rate from daily rate assuming 8-hour day, then apply overtime multiplier
        BigDecimal hourlyRate = dailyRate.divide(BigDecimal.valueOf(8), 4, RoundingMode.HALF_UP);
        BigDecimal overtimePay = hourlyRate
                .multiply(overtimeMultiplier)
                .multiply(overtimeHours)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalPay = basePay.add(overtimePay);

        return new PayrollBreakdown(
                employee.getId(),
                employee.getName(),
                year,
                month,
                employee.getSalaryType(),
                employee.getSalaryAmount(),
                presentDays,
                absentDays,
                overtimeHours,
                basePay,
                overtimePay,
                totalPay,
                formula);
    }
}
