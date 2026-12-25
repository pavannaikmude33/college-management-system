# College Management System — Project Documentation

## 1. Abstract
The College Management System is a web-based application that centralizes and automates core
college operations: student admissions, faculty management, departments and courses, subject
allocation, daily attendance, examinations and results, fee structures and payments, class
timetables, announcements and reporting. It provides three role-based dashboards (Admin,
Faculty, Student) secured with Spring Security and BCrypt password hashing, backed by a
relational MySQL database (H2 for instant dev runs) through Spring Data JPA.

## 2. Problem Statement
Colleges often maintain student, faculty, attendance, examination and fee records in separate
registers/spreadsheets, causing duplication, errors, slow report generation and no real-time
visibility for students/faculty. This system replaces manual record-keeping with one secure,
centralized, database-driven application where every role sees exactly the data it is
authorized for, and statistics/reports are computed from live records.

## 3. Objectives
- Automate admissions, attendance, examinations, results and fee tracking.
- Provide secure role-based access for Admin, Faculty and Students.
- Give students self-service visibility (attendance %, results, timetable, pending fees).
- Let faculty mark attendance and upload marks for their assigned subjects.
- Generate instant reports (student report, fee collection/pending, attendance summary).
- Keep a clean layered architecture that is easy to extend and deploy.

## 4. Software Requirements
| Component | Requirement |
|---|---|
| Language | Java 17+ |
| Framework | Spring Boot 3.3.5 (Web, Security, Data JPA, Thymeleaf, Validation) |
| Database | MySQL 8 (production) / H2 (dev profile) |
| Build tool | Maven (Wrapper included: `./mvnw`) |
| Frontend | HTML, CSS, JavaScript, Thymeleaf templates |
| Browser | Any modern browser (Chrome, Edge, Firefox) |
| Optional | Docker, Postman (API testing), MySQL Workbench |

## 5. Hardware Requirements
| Component | Minimum |
|---|---|
| Processor | Dual-core 2 GHz |
| RAM | 4 GB (8 GB recommended for development) |
| Storage | 2 GB free |
| Network | LAN/Internet for multi-user access |

## 6. System Architecture
```mermaid
flowchart TB
    Browser["Browser (Admin / Faculty / Student)"] -->|HTTPS| Sec["Spring Security<br/>form login, BCrypt, role rules"]
    Sec --> Ctrl["Controller layer<br/>Admin / Faculty / Student / REST API"]
    Ctrl --> Svc["Service layer<br/>business rules, % & fee calculations"]
    Svc --> Repo["Repository layer<br/>Spring Data JPA"]
    Repo --> DB[("MySQL / H2<br/>14 tables")]
    Ctrl --> View["Thymeleaf views<br/>sidebar layout, responsive CSS/JS"]
    View --> Browser
```
Layered architecture: Controller → Service → Repository → Entity/DB, with DTOs for forms/API
responses and a global exception handler. Frontend and backend are served by the same
Spring Boot application (server-rendered Thymeleaf), so deployment is a single JAR/container.

## 7. ER Diagram
```mermaid
erDiagram
    USERS ||--o| STUDENTS : "login for"
    USERS ||--o| FACULTY : "login for"
    DEPARTMENTS ||--o{ COURSES : has
    DEPARTMENTS ||--o{ STUDENTS : has
    DEPARTMENTS ||--o{ FACULTY : has
    COURSES ||--o{ STUDENTS : enrolled_in
    COURSES ||--o{ SUBJECTS : includes
    FACULTY ||--o{ SUBJECTS : "assigned to teach"
    STUDENTS ||--o{ ENROLLMENTS : has
    SUBJECTS ||--o{ ENROLLMENTS : has
    STUDENTS ||--o{ ATTENDANCE : has
    SUBJECTS ||--o{ ATTENDANCE : has
    FACULTY ||--o{ ATTENDANCE : "marks"
    COURSES ||--o{ EXAMINATIONS : has
    STUDENTS ||--o{ RESULTS : has
    EXAMINATIONS ||--o{ RESULTS : has
    SUBJECTS ||--o{ RESULTS : has
    COURSES ||--o{ FEES : "fee structure"
    STUDENTS ||--o{ FEE_PAYMENTS : pays
    FEES ||--o{ FEE_PAYMENTS : "paid against"
    SUBJECTS ||--o{ TIMETABLE : scheduled
    FACULTY ||--o{ TIMETABLE : teaches
    COURSES ||--o{ TIMETABLE : "class schedule"
```

## 8. Database Schema
14 tables: `users, students, faculty, departments, courses, subjects, enrollments, attendance,
examinations, results, fees, fee_payments, timetable, announcements`.
Full MySQL DDL with primary keys, foreign keys, unique constraints
(e.g. one attendance row per student+subject+date, one result per student+exam+subject,
one fee structure per course+semester) is in `database/schema.sql` and matches the JPA entities.

Key relationships: Student/Faculty each link 1:1 to a `users` login; a Subject belongs to a
Course/Department and is assigned to one Faculty; Enrollment joins Student↔Subject;
Attendance/Result/FeePayment/Timetable reference their student/subject/exam/fee/faculty/course.

## 9. Module Descriptions
### 9.1 Admin Module
Login/logout; dashboard with live DB statistics; full CRUD for students (admission auto-creates
the student login and enrolls them in current-semester subjects), faculty, departments, courses,
subjects (including faculty assignment), examinations, fee structures, fee payments, timetable
and announcements; attendance & result record management; student search/filter by
name/roll/email + department; printable per-student report; reports page (counts, fees
collected/pending, per-student attendance & pending fee).
### 9.2 Faculty Module
Login; dashboard; assigned subjects/classes; student lists per subject with attendance %;
bulk daily attendance marking per subject/date (re-marking updates the same record);
authorized attendance status updates; bulk examination marks upload with automatic grade
calculation; student performance view; own timetable; announcements.
### 9.3 Student Module
Login; dashboard (attendance %, pending fee, results count); profile view and update of
permitted fields (email/phone/address only); overall + subject-wise attendance % with records;
examination marks and semester results with grades; class timetable by course; fee details,
payment history and pending amount; announcements.
### 9.4 Authentication & Security
Spring Security form login, BCrypt password hashing, role-based URL authorization
(`/admin/**` ADMIN, `/faculty/**` FACULTY, `/student/**` STUDENT, `/api/students/**`
ADMIN/FACULTY), secure logout, session management, access-denied page, Bean Validation on
all forms, CSRF protection (default), delete confirmations and flash success/error messages.

## 10. API Documentation
Session-authenticated REST APIs (log in first; Postman collection in `docs/postman_collection.json`):
| Method | Endpoint | Access | Response |
|---|---|---|---|
| GET | `/api/stats` | Any logged-in user | `{students, faculty, departments, courses, subjects, feesCollected, announcements}` |
| GET | `/api/students?q=` | ADMIN, FACULTY | `[{id, rollNumber, fullName, email, department, course, semester}]` |
| GET | `/api/announcements` | Any logged-in user | `[{id, title, content, targetRole, createdDate}]` |
Errors return JSON `{status, error, message}` via the global exception handler.

## 11. Installation Instructions
See `README.md`: instant dev run with `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`
(H2), or MySQL run with `DB_URL/DB_USERNAME/DB_PASSWORD` environment variables.
Demo logins: `admin/admin123`, `faculty1/faculty123`, `student1/student123` (change before real use).

## 12. Testing Documentation
Automated tests (`./mvnw test`, JUnit + MockMvc + Spring Security Test, H2 test DB):
| # | Test | Expected |
|---|---|---|
| 1 | Context loads, seeded departments exist | Pass |
| 2 | GET /login without auth | 200 OK |
| 3 | GET /admin/dashboard without auth | Redirect to /login |
| 4 | ADMIN opens dashboard, students, /api/stats | 200 OK + JSON stats |
| 5 | STUDENT opens /admin/dashboard | 403 Forbidden |
| 6 | STUDENT opens own dashboard/attendance/fees | 200 OK |
| 7 | FACULTY opens own dashboard/mark-attendance; /admin/students | 200 OK; 403 |
| 8 | Department create/read/delete via repository | CRUD verified |
| 9 | Attendance % (3P+1L+1A) and grade calculation | 80.0%; A+/A/F correct |
Manual/Postman testing: import `docs/postman_collection.json`, run Login, then Stats/Students/
Announcements. Manual UI checks: CRUD each admin entity, mark attendance as faculty, upload
marks, verify student dashboard %, results and pending fee update; form validation errors;
delete confirmation; unauthorized URL access per role.

## 13. Deployment
Package with `./mvnw clean package` → `target/college-management-system-1.0.0.jar`, or build the
included multi-stage `Dockerfile`. Host on a Java-capable platform (Render, Railway, Fly.io,
VPS/Docker) with managed MySQL; configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` as environment
variables (never commit secrets). Vercel cannot host Spring Boot backends. Frontend and backend
ship together (Thymeleaf), so one deployment serves the whole site; verify by opening the public
URL, logging in with each role, and checking dashboard data.

## 14. Future Enhancements
- Online fee payment gateway (Razorpay/Stripe) with receipts.
- Email/SMS notifications for attendance, results and fee reminders.
- Student document uploads, ID-card generation, library & hostel modules.
- JWT-based APIs + mobile app; attendance via QR/biometric.
- Advanced analytics charts, PDF report export, audit logs, password reset by email.
