import { Component, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from '../../core/api.service';
import { Employee, PayrollBreakdown } from '../../core/models';

@Component({
  selector: 'app-payroll',
  templateUrl: './payroll.component.html',
  styleUrls: ['./payroll.component.css'],
})
export class PayrollComponent implements OnInit {
  employees: Employee[] = [];
  result: PayrollBreakdown | null = null;
  error = '';

  employeeId: number | null = null;
  year = new Date().getFullYear();
  month = new Date().getMonth() + 1;

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.api.getEmployees().subscribe({
      next: (data) => {
        this.employees = data;
        this.employeeId = data[0]?.id ?? null;
      },
      error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Failed to load employees'),
    });
  }

  calculate(): void {
    if (!this.employeeId) {
      return;
    }
    this.error = '';
    this.api.calculatePayroll(this.employeeId, this.year, this.month).subscribe({
      next: (data) => (this.result = data),
      error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Payroll calculation failed'),
    });
  }
}
