# Employee Management System

**Full-Stack Employee Record, Department & Leave Management Platform**

A clean, responsive full-stack HR & employee management web application built with **Spring Boot 4.2 (Java 17)**, **Spring Data JPA**, **MySQL**, and a single-page **HTML5 / CSS3 / Vanilla JavaScript** dashboard with light & dark mode — served seamlessly on `http://localhost:8080/`.

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend API** | Java 17, Spring Boot 4.2.0, Spring WebMVC, Spring Data JPA (Hibernate), Jakarta Bean Validation (`spring-boot-starter-validation`) |
| **Database** | MySQL 8.0+ (`employeedb`), `mysql-connector-j` |
| **Frontend UI** | HTML5, CSS3 (CSS variables, responsive layout, light/dark themes), Vanilla JavaScript (`fetch` API), `localStorage` theme persistence |
| **Build & Tooling** | Maven Wrapper (`mvnw` / `mvnw.cmd`), Eclipse / IntelliJ compatible |

---

## Architecture

```mermaid
flowchart LR
    UI["Browser UI (index.html)\nhttp://localhost:8080/"] -->|"/api/employees, /api/departments, /api/leaves"| CTL["REST Controllers"]
    CTL --> SVC["Service Layer\n(Validation & Business Rules)"]
    SVC --> REPO["Spring Data JPA Repositories"]
    REPO --> DB[("MySQL (:3306)\nemployeedb")]
    CTL -.->|"Exceptions"| ERR["GlobalExceptionHandler\n(@RestControllerAdvice)"]
```

- **Layered Architecture:** Clean separation between Controllers, Services, Repositories, Entities, Enums (`LeaveType`, `LeaveStatus`), and DTO (`PageResult<T>`).
- **Single-Port Full Stack:** Static frontend assets live in `src/main/resources/static/index.html`, so both the web UI and REST API run on `http://localhost:8080/` with zero CORS setup needed.
- **Centralized Error Handling:** `GlobalExceptionHandler` converts Jakarta validation errors (`MethodArgumentNotValidException`) and HTTP status exceptions (`ResponseStatusException`) into consistent JSON responses (`{ "message": "...", "errors": { ... } }`).

---

## Key Features

### Live Dashboard & Theme Support
- Real-time KPI summary cards: **Total Employees**, **Departments**, **Average Salary**, **Total Payroll** (formatted in INR `₹`), and **Pending Leaves**.
- Smooth **Light / Dark Mode** toggle persisted via `localStorage`.
- Toast notifications for every action and server-side validation error.
- Dynamic hash-colored avatars and department badges, with XSS-safe HTML escaping (`esc()`).

### Department Management
- View all departments and create new ones with trimmed, **case-insensitive duplicate protection** (`409 Conflict`).
- Safe deletion rule: prevents deleting a department while employees are still assigned to it (`409 Conflict`).

### Employee Record Management (CRUD + Search + Pagination)
- Create, edit, and delete employee records with full server-side validation (`@NotBlank`, `@Email`, `@NotNull`, `@Positive` salary with `BigDecimal(12,2)` precision).
- Search employees by **department** or **name** (case-insensitive substring match).
- Server-side **pagination, filtering, and multi-field sorting** via `/api/employees/page` using the generic `PageResult<T>` record (supports sorting by `id`, `name`, `email`, `department`, `designation`, `salary`, `joiningDate`; safe page size capped between `1` and `100`).
- Transactional cascade cleanup: deleting an employee automatically removes their associated leave requests (`@Transactional`).

### Leave Management Workflow
- Apply for **`SICK`**, **`CASUAL`**, or **`ANNUAL`** leave with start date, end date, and reason.
- Automatic server-side day count calculation (`getDays()` inclusive).
- Business rules enforced in `LeaveRequestService`:
  - Rejects requests where `endDate < startDate` (`400 Bad Request`).
  - Detects and blocks **overlapping non-rejected leave requests** for the same employee (`409 Conflict`).
  - Initializes status to `PENDING` and records `appliedOn = LocalDate.now()`.
  - Only `PENDING` requests can be **approved**, **rejected**, or **cancelled** (`409 Conflict` otherwise).
- Filter leave requests client-side by employee and status (`PENDING`, `APPROVED`, `REJECTED`).

---

## Project Structure

```text
employee-management-system/
├── pom.xml                                        # Maven config (Java 17, Spring Boot 4.2.0)
├── mvnw / mvnw.cmd                                # Maven Wrapper scripts
├── src/
│   ├── main/
│   │   ├── java/com/example/employeeapp/
│   │   │   ├── EmployeeappApplication.java        # Spring Boot entry point
│   │   │   ├── Department.java                    # Department JPA entity
│   │   │   ├── DepartmentController.java          # /api/departments REST endpoints
│   │   │   ├── DepartmentRepository.java          # JPA repo + case-insensitive check
│   │   │   ├── DepartmentService.java             # Duplicate & dependency guards
│   │   │   ├── Employee.java                      # Employee JPA entity + validation
│   │   │   ├── EmployeeController.java            # /api/employees CRUD, search & page API
│   │   │   ├── EmployeeRepository.java            # JPA repo + JPQL paginated search
│   │   │   ├── EmployeeService.java               # Sorting, pagination, cascade delete
│   │   │   ├── LeaveRequest.java                  # LeaveRequest JPA entity + getDays()
│   │   │   ├── LeaveRequestController.java        # /api/leaves workflow endpoints
│   │   │   ├── LeaveRequestRepository.java        # JPA repo + overlap detection query
│   │   │   ├── LeaveRequestService.java           # Date, overlap & state transition rules
│   │   │   ├── LeaveStatus.java                   # Enum: PENDING, APPROVED, REJECTED
│   │   │   ├── LeaveType.java                     # Enum: SICK, CASUAL, ANNUAL
│   │   │   ├── PageResult.java                    # Generic record for paginated responses
│   │   │   └── GlobalExceptionHandler.java        # @RestControllerAdvice error formatter
│   │   └── resources/
│   │       ├── application.properties             # DB URL, username, ${DB_PASSWORD}, JPA
│   │       └── static/
│   │           └── index.html                     # Complete responsive UI (Light/Dark)
│   └── test/java/com/example/employeeapp/
│       └── EmployeeappApplicationTests.java       # Spring Boot context load test
```

---

## REST API Reference

### Departments (`/api/departments`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/departments` | List all departments |
| `POST` | `/api/departments` | Create a new department (`{ "name": "Engineering" }`) |
| `DELETE` | `/api/departments/{id}` | Delete a department (fails with `409` if employees exist) |

### Employees (`/api/employees`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/employees` | List all employees |
| `GET` | `/api/employees/{id}` | Get a single employee by ID |
| `GET` | `/api/employees/search?dept={query}` | Search employees by department name (case-insensitive) |
| `GET` | `/api/employees/search/name?name={query}` | Search employees by name (case-insensitive) |
| `GET` | `/api/employees/page?name=&dept=&page=0&size=5&sortBy=id&dir=asc` | Paginated, filtered, and sorted employee list (`PageResult<Employee>`) |
| `POST` | `/api/employees` | Create a new employee |
| `PUT` | `/api/employees/{id}` | Update an existing employee |
| `DELETE` | `/api/employees/{id}` | Delete an employee and cascade-delete their leave requests |

#### Sample `POST /api/employees` Payload
```json
{
  "name": "Arun Kumar",
  "email": "arun@company.com",
  "department": { "id": 1 },
  "designation": "Software Developer",
  "salary": 65000,
  "joiningDate": "2026-01-15"
}
```

### Leave Requests (`/api/leaves`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/leaves` | List all leave requests (newest first); optional `?employeeId={id}` filter |
| `POST` | `/api/leaves` | Apply for leave (sets `PENDING` and checks date overlaps) |
| `PUT` | `/api/leaves/{id}/approve` | Approve a `PENDING` leave request |
| `PUT` | `/api/leaves/{id}/reject` | Reject a `PENDING` leave request |
| `DELETE` | `/api/leaves/{id}` | Cancel/delete a `PENDING` leave request |

#### Sample `POST /api/leaves` Payload
```json
{
  "employee": { "id": 1 },
  "leaveType": "SICK",
  "startDate": "2026-12-24",
  "endDate": "2026-12-25",
  "reason": "Fever"
}
```

---

## Database Schema Overview

Hibernate manages table creation and updates automatically (`spring.jpa.hibernate.ddl-auto=update`) inside the `employeedb` MySQL database:

- **`department`**: `id` (PK), `name` (unique, not null)
- **`employee`**: `id` (PK), `name`, `email`, `department_id` (FK → `department.id`), `designation`, `salary` (`DECIMAL(12,2)`), `joining_date`
- **`leave_request`**: `id` (PK), `employee_id` (FK → `employee.id`), `leave_type` (`SICK`/`CASUAL`/`ANNUAL`), `start_date`, `end_date`, `reason`, `status` (`PENDING`/`APPROVED`/`REJECTED`), `applied_on`

---

## Getting Started (Local Setup)

### Prerequisites
- **Java JDK 17+**
- **MySQL 8.0+** running locally on port `3306`

### 1. Clone the Repository
```bash
git clone https://github.com/mohamedthalha-m/employee-management-system.git
cd employee-management-system
```

### 2. Create the MySQL Database
```sql
CREATE DATABASE employeedb;
```

### 3. Set Database Password & Run

Database credentials are **not** hardcoded in the repository. Set `DB_PASSWORD` before starting:

**Windows (PowerShell):**
```powershell
$env:DB_PASSWORD="your_mysql_root_password"
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
export DB_PASSWORD="your_mysql_root_password"
./mvnw spring-boot:run
```

### 4. Open the Application
Visit **http://localhost:8080/** in your browser.

---

## Environment Variables

| Variable | Required | Description |
| :--- | :--- | :--- |
| `DB_PASSWORD` | Yes | Password for MySQL user `root` (`employeedb`) |

---

## Build & Test

```bash
# Run tests (requires DB_PASSWORD and a running MySQL instance)
./mvnw test

# Package executable JAR
./mvnw clean package -DskipTests
```

---

## Roadmap & Future Enhancements

- Wire the server-side pagination/sorting endpoint (`/api/employees/page`) directly into the frontend table controls.
- Add department delete buttons and employee count badges to the UI.
- Add authentication & role-based access control (HR Admin vs. Employee).
- Add unique email constraint and leave balance tracking per employee/type.
- Add unit/integration tests using an in-memory test profile (H2) and a GitHub Actions CI workflow.
- Add `Dockerfile` and `docker-compose.yml` for one-command deployment with MySQL.

---

## Author

**Mohamed Thalha M** — [@mohamedthalha-m](https://github.com/mohamedthalha-m)
