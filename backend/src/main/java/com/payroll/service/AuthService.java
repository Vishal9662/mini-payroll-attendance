package com.payroll.service;

import com.payroll.domain.entity.Employee;
import com.payroll.dto.AuthDtos.AuthResponse;
import com.payroll.dto.AuthDtos.LoginRequest;
import com.payroll.exception.ResourceNotFoundException;
import com.payroll.repository.EmployeeRepository;
import com.payroll.security.EmployeePrincipal;
import com.payroll.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            EmployeeRepository employeeRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.employeeRepository = employeeRepository;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));

        EmployeePrincipal principal = (EmployeePrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(
                principal.getId(),
                principal.getUsername(),
                principal.getSystemRole().name());

        return new AuthResponse(
                token,
                principal.getId(),
                principal.getName(),
                principal.getUsername(),
                principal.getSystemRole());
    }

    public Employee requireEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }
}
