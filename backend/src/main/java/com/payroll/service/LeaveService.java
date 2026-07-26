package com.payroll.service;

import com.payroll.domain.entity.Employee;
import com.payroll.domain.entity.LeaveRequest;
import com.payroll.domain.enums.LeaveStatus;
import com.payroll.dto.LeaveDtos.ApplyLeaveRequest;
import com.payroll.dto.LeaveDtos.LeaveResponse;
import com.payroll.dto.LeaveDtos.ReviewLeaveRequest;
import com.payroll.exception.BusinessException;
import com.payroll.exception.ResourceNotFoundException;
import com.payroll.repository.LeaveRequestRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeService employeeService;

    public LeaveService(LeaveRequestRepository leaveRequestRepository, EmployeeService employeeService) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.employeeService = employeeService;
    }

    @Transactional
    public LeaveResponse apply(ApplyLeaveRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BusinessException("Leave end date cannot be before start date");
        }

        Employee employee = employeeService.getEntity(request.employeeId());
        LeaveRequest leave = new LeaveRequest();
        leave.setEmployee(employee);
        leave.setStartDate(request.startDate());
        leave.setEndDate(request.endDate());
        leave.setReason(request.reason().trim());
        leave.setStatus(LeaveStatus.PENDING);

        return toResponse(leaveRequestRepository.save(leave));
    }

    @Transactional
    public LeaveResponse review(Long leaveId, ReviewLeaveRequest request, Long reviewerId) {
        if (request.status() != LeaveStatus.APPROVED && request.status() != LeaveStatus.REJECTED) {
            throw new BusinessException("Review status must be APPROVED or REJECTED");
        }

        LeaveRequest leave = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + leaveId));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException("Only pending leave requests can be reviewed");
        }

        Employee reviewer = employeeService.getEntity(reviewerId);
        leave.setStatus(request.status());
        leave.setReviewComment(request.reviewComment());
        leave.setReviewedBy(reviewer);
        leave.setReviewedAt(Instant.now());

        return toResponse(leaveRequestRepository.save(leave));
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> findAll() {
        return leaveRequestRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> findByEmployee(Long employeeId) {
        employeeService.getEntity(employeeId);
        return leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId).stream()
                .map(this::toResponse)
                .toList();
    }

    private LeaveResponse toResponse(LeaveRequest leave) {
        return new LeaveResponse(
                leave.getId(),
                leave.getEmployee().getId(),
                leave.getEmployee().getName(),
                leave.getStartDate(),
                leave.getEndDate(),
                leave.getReason(),
                leave.getStatus(),
                leave.getReviewComment(),
                leave.getReviewedBy() == null ? null : leave.getReviewedBy().getId(),
                leave.getReviewedBy() == null ? null : leave.getReviewedBy().getName());
    }
}
