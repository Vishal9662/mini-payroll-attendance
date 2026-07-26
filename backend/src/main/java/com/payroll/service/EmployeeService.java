package com.payroll.service;

import com.payroll.domain.entity.Employee;
import com.payroll.domain.enums.UserRole;
import com.payroll.dto.EmployeeDtos.CreateEmployeeRequest;
import com.payroll.dto.EmployeeDtos.EmployeeResponse;
import com.payroll.exception.BusinessException;
import com.payroll.exception.ResourceNotFoundException;
import com.payroll.repository.EmployeeRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public EmployeeResponse create(CreateEmployeeRequest request) {
        if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessException("Employee with email already exists: " + request.email());
        }

        Employee employee = new Employee();
        employee.setName(request.name().trim());
        employee.setEmail(request.email().trim().toLowerCase());
        employee.setPasswordHash(passwordEncoder.encode(request.password()));
        employee.setRole(request.role());
        employee.setSalaryType(request.salaryType());
        employee.setSalaryAmount(request.salaryAmount());
        employee.setSystemRole(request.systemRole() == null ? UserRole.EMPLOYEE : request.systemRole());

        return toResponse(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Employee getEntity(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getRole(),
                employee.getSalaryType(),
                employee.getSalaryAmount(),
                employee.getSystemRole());
    }
}
