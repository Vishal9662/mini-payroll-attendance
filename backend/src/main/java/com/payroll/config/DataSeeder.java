package com.payroll.config;

import com.payroll.domain.entity.Employee;
import com.payroll.domain.enums.SalaryType;
import com.payroll.domain.enums.UserRole;
import com.payroll.domain.enums.WorkMode;
import com.payroll.repository.EmployeeRepository;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedSampleEmployee();
    }

    private void seedAdmin() {
        if (employeeRepository.existsByEmailIgnoreCase("admin@payroll.local")) {
            return;
        }
        Employee admin = new Employee();
        admin.setName("System Admin");
        admin.setEmail("admin@payroll.local");
        admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
        admin.setRole(WorkMode.OFFICE);
        admin.setSalaryType(SalaryType.MONTHLY);
        admin.setSalaryAmount(new BigDecimal("75000.00"));
        admin.setSystemRole(UserRole.ADMIN);
        employeeRepository.save(admin);
        log.info("Seeded default admin user: admin@payroll.local / Admin@123");
    }

    private void seedSampleEmployee() {
        if (employeeRepository.existsByEmailIgnoreCase("alex@payroll.local")) {
            return;
        }
        Employee employee = new Employee();
        employee.setName("Alex Kumar");
        employee.setEmail("alex@payroll.local");
        employee.setPasswordHash(passwordEncoder.encode("Employee@123"));
        employee.setRole(WorkMode.WFH);
        employee.setSalaryType(SalaryType.MONTHLY);
        employee.setSalaryAmount(new BigDecimal("45000.00"));
        employee.setSystemRole(UserRole.EMPLOYEE);
        employeeRepository.save(employee);
        log.info("Seeded sample employee: alex@payroll.local / Employee@123");
    }
}
