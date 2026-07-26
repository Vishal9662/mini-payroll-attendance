import { Injectable, Inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './api-token';
import {
  Attendance,
  AttendanceStatus,
  Employee,
  LeaveRequest,
  LeaveStatus,
  PayrollBreakdown,
  SalaryType,
  UserRole,
  WorkMode,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(
    private readonly http: HttpClient,
    @Inject(API_BASE_URL) private readonly apiUrl: string
  ) {}

  getEmployees(): Observable<Employee[]> {
    return this.http.get<Employee[]>(`${this.apiUrl}/employees`);
  }

  createEmployee(payload: {
    name: string;
    email: string;
    password: string;
    role: WorkMode;
    salaryType: SalaryType;
    salaryAmount: number;
    systemRole?: UserRole;
  }): Observable<Employee> {
    return this.http.post<Employee>(`${this.apiUrl}/employees`, payload);
  }

  markAttendance(payload: {
    employeeId: number;
    date: string;
    status: AttendanceStatus;
    overtimeHours: number;
  }): Observable<Attendance> {
    return this.http.post<Attendance>(`${this.apiUrl}/attendance`, payload);
  }

  bulkAttendance(payload: {
    date: string;
    records: Array<{
      employeeId: number;
      status: AttendanceStatus;
      overtimeHours: number;
    }>;
  }): Observable<Attendance[]> {
    return this.http.post<Attendance[]>(`${this.apiUrl}/attendance/bulk`, payload);
  }

  getAttendanceByEmployee(employeeId: number): Observable<Attendance[]> {
    return this.http.get<Attendance[]>(`${this.apiUrl}/attendance/employee/${employeeId}`);
  }

  applyLeave(payload: {
    employeeId: number;
    startDate: string;
    endDate: string;
    reason: string;
  }): Observable<LeaveRequest> {
    return this.http.post<LeaveRequest>(`${this.apiUrl}/leaves`, payload);
  }

  getLeaves(): Observable<LeaveRequest[]> {
    return this.http.get<LeaveRequest[]>(`${this.apiUrl}/leaves`);
  }

  reviewLeave(id: number, status: LeaveStatus, reviewComment?: string): Observable<LeaveRequest> {
    return this.http.put<LeaveRequest>(`${this.apiUrl}/leaves/${id}/review`, {
      status,
      reviewComment,
    });
  }

  calculatePayroll(employeeId: number, year: number, month: number): Observable<PayrollBreakdown> {
    return this.http.get<PayrollBreakdown>(
      `${this.apiUrl}/payroll/employee/${employeeId}?year=${year}&month=${month}`
    );
  }
}
