import { Component, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Attendance, AttendanceStatus, Employee } from '../../core/models';

@Component({
  selector: 'app-attendance',
  templateUrl: './attendance.component.html',
  styleUrls: ['./attendance.component.css'],
})
export class AttendanceComponent implements OnInit {
  employees: Employee[] = [];
  records: Attendance[] = [];
  error = '';
  success = '';

  employeeId: number | null = null;
  date = new Date().toISOString().slice(0, 10);
  status: AttendanceStatus = 'PRESENT';
  overtimeHours = 0;

  bulkDate = new Date().toISOString().slice(0, 10);
  bulkRows: Array<{ employeeId: number; name: string; status: AttendanceStatus; overtimeHours: number }> = [];

  constructor(
    private readonly api: ApiService,
    public readonly auth: AuthService
  ) {}

  ngOnInit(): void {
    this.api.getEmployees().subscribe({
      next: (data) => {
        this.employees = data;
        if (data.length) {
          this.employeeId = data[0].id;
          this.loadHistory();
        }
        this.bulkRows = data.map((e) => ({
          employeeId: e.id,
          name: e.name,
          status: 'PRESENT' as AttendanceStatus,
          overtimeHours: 0,
        }));
      },
      error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Failed to load employees'),
    });
  }

  loadHistory(): void {
    if (!this.employeeId) {
      return;
    }
    this.api.getAttendanceByEmployee(this.employeeId).subscribe({
      next: (data) => (this.records = data),
      error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Failed to load attendance'),
    });
  }

  mark(): void {
    if (!this.employeeId) {
      return;
    }
    this.error = '';
    this.success = '';
    this.api
      .markAttendance({
        employeeId: this.employeeId,
        date: this.date,
        status: this.status,
        overtimeHours: this.overtimeHours,
      })
      .subscribe({
        next: () => {
          this.success = 'Attendance saved';
          this.loadHistory();
        },
        error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Mark failed'),
      });
  }

  markBulk(): void {
    this.error = '';
    this.success = '';
    this.api
      .bulkAttendance({
        date: this.bulkDate,
        records: this.bulkRows.map((r) => ({
          employeeId: r.employeeId,
          status: r.status,
          overtimeHours: r.overtimeHours,
        })),
      })
      .subscribe({
        next: () => {
          this.success = `Bulk attendance saved for ${this.bulkRows.length} employees`;
          this.loadHistory();
        },
        error: (err: HttpErrorResponse) => (this.error = err.error?.message || 'Bulk mark failed'),
      });
  }
}
