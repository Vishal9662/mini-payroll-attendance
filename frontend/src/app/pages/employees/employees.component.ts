import { Component, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Employee, SalaryType, UserRole, WorkMode } from '../../core/models';

@Component({
  selector: 'app-employees',
  templateUrl: './employees.component.html',
  styleUrls: ['./employees.component.css'],
})
export class EmployeesComponent implements OnInit {
  employees: Employee[] = [];
  error = '';
  success = '';

  name = '';
  email = '';
  password = '';
  role: WorkMode = 'OFFICE';
  salaryType: SalaryType = 'MONTHLY';
  salaryAmount = 40000;
  systemRole: UserRole = 'EMPLOYEE';

  constructor(
    private readonly api: ApiService,
    public readonly auth: AuthService
  ) {}

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.api.getEmployees().subscribe({
      next: (data) => (this.employees = data),
      error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Failed to load employees'),
    });
  }

  create(): void {
    this.error = '';
    this.success = '';
    this.api
      .createEmployee({
        name: this.name,
        email: this.email,
        password: this.password,
        role: this.role,
        salaryType: this.salaryType,
        salaryAmount: this.salaryAmount,
        systemRole: this.systemRole,
      })
      .subscribe({
        next: () => {
          this.success = 'Employee created';
          this.name = '';
          this.email = '';
          this.password = '';
          this.reload();
        },
        error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Create failed'),
      });
  }
}
