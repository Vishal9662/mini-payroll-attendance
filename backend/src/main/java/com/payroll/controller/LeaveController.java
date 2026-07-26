package com.payroll.controller;

import com.payroll.dto.LeaveDtos.ApplyLeaveRequest;
import com.payroll.dto.LeaveDtos.LeaveResponse;
import com.payroll.dto.LeaveDtos.ReviewLeaveRequest;
import com.payroll.security.EmployeePrincipal;
import com.payroll.service.LeaveService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    public ResponseEntity<LeaveResponse> apply(@Valid @RequestBody ApplyLeaveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leaveService.apply(request));
    }

    @PutMapping("/{id}/review")
    public ResponseEntity<LeaveResponse> review(
            @PathVariable Long id,
            @Valid @RequestBody ReviewLeaveRequest request,
            @AuthenticationPrincipal EmployeePrincipal principal) {
        return ResponseEntity.ok(leaveService.review(id, request, principal.getId()));
    }

    @GetMapping
    public ResponseEntity<List<LeaveResponse>> getAll() {
        return ResponseEntity.ok(leaveService.findAll());
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponse>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(leaveService.findByEmployee(employeeId));
    }
}
