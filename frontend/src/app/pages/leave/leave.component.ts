import { Component, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Employee, LeaveRequest } from '../../core/models';

@Component({
  selector: 'app-leave',
  templateUrl: './leave.component.html',
  styleUrls: ['./leave.component.css'],
})
export class LeaveComponent implements OnInit {
  employees: Employee[] = [];
  leaves: LeaveRequest[] = [];
  error = '';
  success = '';

  employeeId: number | null = null;
  startDate = new Date().toISOString().slice(0, 10);
  endDate = new Date().toISOString().slice(0, 10);
  reason = '';

  constructor(
    private readonly api: ApiService,
    public readonly auth: AuthService
  ) {}

  ngOnInit(): void {
    this.api.getEmployees().subscribe({
      next: (data) => {
        this.employees = data;
        this.employeeId = data[0]?.id ?? null;
      },
    });
    this.reload();
  }

  reload(): void {
    this.api.getLeaves().subscribe({
      next: (data) => (this.leaves = data),
      error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Failed to load leaves'),
    });
  }

  apply(): void {
    if (!this.employeeId) {
      return;
    }
    this.error = '';
    this.success = '';
    this.api
      .applyLeave({
        employeeId: this.employeeId,
        startDate: this.startDate,
        endDate: this.endDate,
        reason: this.reason,
      })
      .subscribe({
        next: () => {
          this.success = 'Leave applied';
          this.reason = '';
          this.reload();
        },
        error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Apply failed'),
      });
  }

  review(id: number, status: 'APPROVED' | 'REJECTED'): void {
    this.api.reviewLeave(id, status).subscribe({
      next: () => {
        this.success = `Leave ${status.toLowerCase()}`;
        this.reload();
      },
      error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Review failed'),
    });
  }
}
