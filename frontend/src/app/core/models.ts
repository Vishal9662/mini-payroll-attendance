export type WorkMode = 'WFH' | 'OFFICE' | 'ON_SITE';
export type SalaryType = 'MONTHLY' | 'DAILY';
export type AttendanceStatus = 'PRESENT' | 'ABSENT';
export type LeaveStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
export type UserRole = 'ADMIN' | 'EMPLOYEE';

export interface Employee {
  id: number;
  name: string;
  email: string;
  role: WorkMode;
  salaryType: SalaryType;
  salaryAmount: number;
  systemRole: UserRole;
}

export interface Attendance {
  id: number;
  employeeId: number;
  employeeName: string;
  date: string;
  status: AttendanceStatus;
  overtimeHours: number;
}

export interface LeaveRequest {
  id: number;
  employeeId: number;
  employeeName: string;
  startDate: string;
  endDate: string;
  reason: string;
  status: LeaveStatus;
  reviewComment?: string;
  reviewedById?: number;
  reviewedByName?: string;
}

export interface PayrollBreakdown {
  employeeId: number;
  employeeName: string;
  year: number;
  month: number;
  salaryType: SalaryType;
  salaryAmount: number;
  presentDays: number;
  absentDays: number;
  overtimeHours: number;
  basePay: number;
  overtimePay: number;
  totalPay: number;
  formula: string;
}

export interface AuthResponse {
  token: string;
  employeeId: number;
  name: string;
  email: string;
  systemRole: UserRole;
}
