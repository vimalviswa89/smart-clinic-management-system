# Smart Clinic Management System

Capstone project for a role-based clinic application with Admin, Doctor, and Patient portals.

Repository: https://github.com/vimalviswa89/smart-clinic-management-system

This repository is being built in phases. Phase 3 adds JPA entities, MongoDB audit documents, repositories, and MySQL scripts. Portals, JWT login, Docker, and CI are not implemented yet.

## Current status

- Java 17, Spring Boot 3.5.16, Maven Wrapper
- Package structure under `com.smartclinic`
- JPA entities for users, doctors, patients, appointments, prescriptions, specialities, and doctor availability
- MongoDB `AuditLog` document and repository
- `database/schema.sql`, `database/seed.sql`, `database/stored-procedures.sql`
- Placeholder home page at `/`
- MySQL and MongoDB are required to start the application; they are not installed on the current machine

## Prerequisites

- JDK 17
- MySQL 8.x
- MongoDB 8.x
- Git

Maven does not need to be installed globally. Use `mvnw.cmd` on Windows.

## Configure

1. Copy `.env.example` to `.env`.
2. Set database credentials and `JWT_SECRET`.
3. Export those values in your shell before starting the app. Spring Boot does not load `.env` automatically unless a later phase adds that support.

Example (PowerShell):

```powershell
$env:MYSQL_PASSWORD = "your_local_password"
$env:JWT_SECRET = "replace_with_a_long_random_secret_at_least_32_chars"
```

## Database setup

After MySQL is installed:

```sql
SOURCE database/schema.sql;
SOURCE database/seed.sql;
SOURCE database/stored-procedures.sql;
```

`seed.sql` inserts exactly five patients. Local demo accounts use the password `Password123!`, stored only as a BCrypt hash.

Example report calls:

```sql
CALL GetDailyAppointmentReportByDoctor('2026-06-15');
CALL GetDoctorWithMostPatientsByMonth(6, 2026);
CALL GetDoctorWithMostPatientsByYear(2026);
```

## Build and test

```powershell
.\mvnw.cmd clean verify
```

Repository tests use in-memory H2. They do not prove that MySQL or MongoDB is reachable.

## Run

The application will not start until MySQL and MongoDB are available and `schema.sql` has been applied. `spring.jpa.hibernate.ddl-auto` is `validate`.

```powershell
.\mvnw.cmd spring-boot:run
```

## Academic integrity

Follow your Coursera / university rules for AI assistance. You are responsible for understanding, testing, and submitting the work.
