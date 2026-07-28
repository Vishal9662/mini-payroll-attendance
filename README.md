# Mini Payroll & Attendance System (PayLedger)

Production-oriented SaaS MVP for employee management, attendance, leave, and payroll.

## Live URL
- **App:** https://friendly-barnacle-vj95x5x9rwpcw5v6-4200.app.github.dev/login
- **GitHub:** https://github.com/Vishal9662/mini-payroll-attendance

### Demo login
| Email | Password | Role |
|-------|----------|------|
| admin@payroll.local | Admin@123 | ADMIN |
| alex@payroll.local | Employee@123 | EMPLOYEE |

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 17, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA |
| Frontend | Angular 15 |
| Database | MySQL 8.4 |
| Packaging | Docker + Docker Compose |

## Local Setup Instructions

### Prerequisites

- Java 17+
- Node.js 18+
- Angular CLI 15+
- Docker Desktop
- Docker Compose

### Run Using Docker Compose (Recommended)

Clone repository:

```bash
git clone https://github.com/Vishal9662/mini-payroll-attendance.git

cd mini-payroll-attendance

Start application:

docker compose up --build

Application URLs:

Frontend:
http://localhost

Backend API:
http://localhost:8080/api

Database:
MySQL container exposed internally through Docker Compose

Run Without Docker
Backend:
cd backend
./mvnw spring-boot:run

Frontend:
cd frontend
npm install
ng serve
http://localhost:4200
```

## Architecture

```
                 Browser
                    |
                    HTTPS
                    |
              Nginx Gateway
                    |
        +-----------+-----------+
        |                       |
 Angular Static Files      Spring Boot API
                                |
                              JPA/Hibernate
                                |
                              MySQL
```

- **Stateless API** secured with JWT bearer tokens
- **Role-based access**: `ADMIN` vs `EMPLOYEE`
- **Domain services** own business rules (payroll formula, leave review, overtime validation)
- **Frontend** talks only to `/api/*` endpoints; no business logic hardcoded in UI

## Deployment

The application is containerized using Docker.

Docker Compose manages:

- Angular frontend container
- Nginx gateway container
- Spring Boot backend container
- MySQL database container

The deployed application is accessible using the live URL mentioned above.

## Database Schema & Relationships

### `employees`
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK AI | |
| name | VARCHAR | |
| email | VARCHAR UNIQUE | login identity |
| password_hash | VARCHAR | BCrypt |
| role | ENUM | Work mode: `WFH`, `OFFICE`, `ON_SITE` |
| salary_type | ENUM | `MONTHLY`, `DAILY` |
| salary_amount | DECIMAL | monthly salary or daily wage |
| system_role | ENUM | Access role: `ADMIN`, `EMPLOYEE` |

### `attendance`
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK AI | |
| employee_id | FK → employees | many attendance rows per employee |
| attendance_date | DATE | unique per employee |
| status | ENUM | `PRESENT`, `ABSENT` |
| overtime_hours | DECIMAL | extra feature |

### `leave_requests`
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK AI | |
| employee_id | FK → employees | applicant |
| start_date / end_date | DATE | |
| reason | VARCHAR | |
| status | ENUM | `PENDING`, `APPROVED`, `REJECTED` |
| reviewed_by | FK → employees | nullable until reviewed |
| review_comment | VARCHAR | |

**Relationships**
- Employee **1 — N** Attendance
- Employee **1 — N** LeaveRequest (as applicant)
- Employee **1 — N** LeaveRequest (as reviewer)

## Payroll Logic

Configured via `app.payroll.*` (not hardcoded in controllers):

- **Monthly:** `(salaryAmount / daysInMonth) × presentDays`
- **Daily:** `salaryAmount × presentDays`
- **Overtime (extra):** `(dailyRate / 8) × overtimeMultiplier × overtimeHours`
- **Total:** `basePay + overtimePay`

Default: `daysInMonth=30`, `overtimeMultiplier=1.5`.

## Extra Features

1. **Role-based access (JWT)** — only ADMIN can create employees, bulk-mark attendance, and approve/reject leave
2. **Overtime tracking** — stored on attendance and included in payroll breakdown
3. **Bulk attendance** — mark many employees for one date in a single API call

## API Endpoints

### Auth
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/login` | Public | Login, returns JWT |
| GET | `/api/health` | Public | Health check |

### Employees
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/employees` | ADMIN | Create employee |
| GET | `/api/employees` | Auth | List employees |
| GET | `/api/employees/{id}` | Auth | Get employee |

### Attendance
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/attendance` | Auth | Mark attendance |
| POST | `/api/attendance/bulk` | ADMIN | Bulk mark |
| GET | `/api/attendance/employee/{id}` | Auth | History by employee |

### Leave
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/leaves` | Auth | Apply leave |
| PUT | `/api/leaves/{id}/review` | ADMIN | Approve/Reject |
| GET | `/api/leaves` | Auth | List all |
| GET | `/api/leaves/employee/{id}` | Auth | By employee |

### Payroll
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/payroll/calculate` | Auth | Calculate with body |
| GET | `/api/payroll/employee/{id}?year=&month=` | Auth | Calculate via query |


### Seed users

| Email | Password | Role |
|-------|----------|------|
| admin@payroll.local | Admin@123 | ADMIN |
| alex@payroll.local | Employee@123 | EMPLOYEE |


## Architecture Decisions

1. **Work mode vs system role** — Assignment field `role` maps to work location (`WFH`/`OFFICE`/`ON_SITE`). Access control uses separate `systemRole` so RBAC does not collide with domain vocabulary.
2. **Upsert attendance** — Re-marking the same employee/date updates the existing row (unique constraint) instead of creating duplicates.
3. **Approved leave does not auto-mark attendance** — Leave approval is a workflow event; payroll uses explicit attendance records so finance stays deterministic.
4. **Config-driven payroll constants** — Day divisor and OT multiplier live in config for SaaS flexibility.

## Assumptions

- Calendar month attendance window is used for payroll; divisor is fixed at 30 for monthly staff (per assignment).
- Overtime assumes an 8-hour standard day when deriving hourly rate.
- One leave review action is final; only `PENDING` requests can be reviewed.
- Demo credentials are seeded for evaluation only — rotate secrets before real production use.

## Project Structure

```
backend/     Spring Boot API
frontend/    Angular UI
docker-compose.yml
README.md
```
