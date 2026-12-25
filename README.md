# College Management System

A complete, professional College Management System built with **Java 17, Spring Boot 3.3.5,
Spring Security, Spring Data JPA, MySQL, Thymeleaf, HTML/CSS/JavaScript**.

Separate role-based dashboards for **Admin**, **Faculty** and **Student** covering admissions,
departments, courses, subjects & faculty assignment, attendance, examinations & results,
fee structures & payments (paid/pending), timetables, announcements and reports.
All data is stored in a real database — dashboard statistics, tables and forms all read/write DB records.

## Demo Login Credentials (seeded automatically, change before real use!)

| Role    | Username   | Password     |
|---------|------------|--------------|
| Admin   | `admin`    | `admin123`   |
| Faculty | `faculty1` | `faculty123` |
| Student | `student1` | `student123` |

A second demo student `student2 / student123` is also seeded. Passwords are BCrypt-hashed in the DB.
Minimal reference data (2 departments, courses, 3 subjects, fee structure, timetable,
examination, announcements) is seeded idempotently on first start so every dashboard works immediately.

## Option A — Run instantly (dev profile, H2 in-memory DB, no MySQL needed)

Requirements: JDK 17+ (Maven is provided via the Maven Wrapper `./mvnw`).

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Open http://localhost:8080 and log in with a demo account above.
H2 console (dev only): http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:mem:collegedb`, user `sa`, empty password).

> Note: dev profile uses an in-memory H2 database — data resets on restart.
> It exists so the project runs/tests anywhere instantly. Production uses MySQL (below).

## Option B — Run with MySQL (default / production profile)

1. Install MySQL 8 and create the database + a dedicated user:

```sql
CREATE DATABASE college_management;
CREATE USER 'college_user'@'localhost' IDENTIFIED BY 'your-strong-password';
GRANT ALL PRIVILEGES ON college_management.* TO 'college_user'@'localhost';
FLUSH PRIVILEGES;
```

   (Optional) Pre-create all 14 tables with the reference DDL: `mysql -u root -p < database/schema.sql`
   Otherwise JPA creates/updates tables automatically on startup (`ddl-auto=update`).

2. Configure credentials through **environment variables only** (never commit passwords):

```bash
export DB_URL="jdbc:mysql://localhost:3306/college_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Kolkata"
export DB_USERNAME="college_user"
export DB_PASSWORD="your-strong-password"
./mvnw spring-boot:run
```

   See `.env.example` for the variable list and `src/main/resources/application.properties`
   for how they are read. `application-dev.properties` holds the H2 dev profile.

## Build a production JAR

```bash
./mvnw clean package -DskipTests
java -jar target/college-management-system-1.0.0.jar
```

## Run tests

```bash
./mvnw test
```

Tests cover: context load, public login page, unauthenticated redirect to login,
role-based access (Admin allowed, Student/Faculty denied on admin pages and vice-versa),
REST API stats, department CRUD, attendance-percentage and grade calculation.

## REST APIs (session-authenticated)

| Method | Endpoint              | Access        | Description                    |
|--------|-----------------------|---------------|--------------------------------|
| GET    | `/api/stats`          | Any logged-in | Dashboard statistics (JSON)    |
| GET    | `/api/students?q=...` | ADMIN/FACULTY | List / search students (JSON)  |
| GET    | `/api/announcements`  | Any logged-in | Active announcements (JSON)    |

Import `docs/postman_collection.json` into Postman to test them
(log in first via the collection's Login request so the session cookie is set).

## Deployment

This is a Spring Boot **backend** application — it needs a Java host.
**Vercel cannot host Spring Boot backends** (it hosts static sites/serverless functions).
Good options: **Render, Railway, Fly.io, a VPS, or any Docker host**, with a managed MySQL
(e.g. Railway MySQL, Aiven, PlanetScale-compatible MySQL, or MySQL on the VPS).

Docker (included `Dockerfile`, multi-stage Maven build → JRE runtime):

```bash
docker build -t college-management-system .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://<mysql-host>:3306/college_management?useSSL=false&serverTimezone=Asia/Kolkata" \
  -e DB_USERNAME="college_user" -e DB_PASSWORD="<secret>" \
  college-management-system
```

On Render/Railway: connect the GitHub repo, choose Docker deployment (or Java/Maven build
`./mvnw clean package -DskipTests` with start command `java -jar target/*.jar`),
set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (and `PORT` if required) as environment variables,
then open the public URL and log in. Frontend (Thymeleaf pages) and backend are served by the
same Spring Boot app, so there is no separate frontend deployment or CORS setup.
**Never put database passwords or secrets in GitHub** — use the platform's env-var settings.

Before real deployment: change/remove demo accounts, use HTTPS (platform-provided),
and set a strong MySQL password.

## Project Structure

```
src/main/java/com/pavan/college/
  CollegeApplication.java        Entry point
  config/                        SecurityConfig, DataInitializer (seed), GlobalModelAdvice
  controller/                    Home, Admin, AdminAcademic, AdminRecords, Faculty, Student, Api
  service/                       Student, Faculty, Academic, Attendance, Result, Fee services
  repository/                    Spring Data JPA repositories (14)
  entity/                        JPA entities for the 14 tables + Role/AttendanceStatus enums
  dto/                           StudentForm, FacultyForm, ProfileForm, ApiDtos
  security/                      AppUserDetailsService
  exception/                     ResourceNotFoundException, GlobalExceptionHandler
src/main/resources/
  application.properties         MySQL (env vars) — default/production
  application-dev.properties     H2 in-memory — instant dev run
  templates/                     Thymeleaf: admin/ faculty/ student/ fragments/ login
  static/css/app.css             Responsive sidebar UI (no CDN, works offline)
  static/js/app.js               Sidebar toggle, table search, delete confirmation
database/schema.sql              MySQL DDL for all 14 tables
docs/PROJECT_DOCUMENTATION.md    Full project documentation (abstract, ER diagram, APIs...)
docs/postman_collection.json     Postman collection for REST APIs
Dockerfile                       Production container build
```

## Documentation

See **[docs/PROJECT_DOCUMENTATION.md](docs/PROJECT_DOCUMENTATION.md)** for the abstract,
problem statement, objectives, requirements, architecture & ER diagrams, database schema,
module descriptions, API documentation, installation, testing and future enhancements.
