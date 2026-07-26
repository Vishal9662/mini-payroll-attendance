package com.payroll.controller;

import com.payroll.dto.PayrollDtos.PayrollBreakdown;
import com.payroll.dto.PayrollDtos.PayrollRequest;
import com.payroll.service.PayrollService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<PayrollBreakdown> calculate(@Valid @RequestBody PayrollRequest request) {
        return ResponseEntity.ok(payrollService.calculate(request.employeeId(), request.year(), request.month()));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<PayrollBreakdown> calculateGet(
            @PathVariable Long employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(payrollService.calculate(employeeId, year, month));
    }
}
