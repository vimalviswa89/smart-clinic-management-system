# Smart Clinic Management System

Capstone project for a role-based clinic application with Admin, Doctor, and Patient portals.

Repository: https://github.com/vimalviswa89/smart-clinic-management-system

This repository is being built in phases. Phase 4 adds JWT authentication, REST APIs, service-layer booking rules, centralized error handling, and optional MongoDB audit logging. Thymeleaf portals, Docker, and CI are not implemented yet.

## Current status

- Java 17, Spring Boot 3.5.16, Maven Wrapper
- Package structure under `com.smartclinic`
- JPA entities, repositories, and MySQL scripts from Phase 3
- JWT login, BCrypt password hashing, and role-based API authorization
- REST endpoints for authentication, doctors, patients, appointments, and prescriptions
- Placeholder home page at `/`
- MySQL is required to start the application; MongoDB is required only for persisted audit logs
- MySQL and MongoDB are not installed on the current machine, so live database integration has not been verified

## Prerequisites

- JDK 17
- MySQL 8.x
- MongoDB 8.x, if audit logs should be stored
- Git

Maven does not need to be installed globally. Use `mvnw.cmd` on Windows.

## Configure

1. Copy `.env.example` to `.env`.
2. Set database credentials and JWT values.
3. Export those values in your shell before starting the app. Spring Boot does not load `.env` automatically.

Required JWT settings:

| Variable | Purpose |
| --- | --- |
| `JWT_SECRET` | HMAC signing key. Must be at least 32 characters. |
| `JWT_EXPIRATION_MS` | Token lifetime in milliseconds. Default `86400000` (24 hours). |

Example (PowerShell):

```powershell
$env:MYSQL_PASSWORD = "your_local_password"
$env:JWT_SECRET = "replace_with_a_long_random_secret_at_least_32_chars"
$env:JWT_EXPIRATION_MS = "86400000"
$env:MONGODB_URI = "mongodb://localhost:27017/smart_clinic"
```

## Authentication flow

1. A patient registers with `POST /api/auth/register`. The API always creates a `PATIENT` account and rejects `ADMIN` or `DOCTOR` self-registration.
2. The user logs in with `POST /api/auth/login`.
3. The API returns a JWT. Send it on later requests as `Authorization: Bearer <token>`.
4. Passwords are stored only as BCrypt hashes. Auth responses never include the hash.
5. Protected endpoints require a valid token. Role and ownership checks then decide whether the caller may read or change the requested record.

Supported roles: `ADMIN`, `DOCTOR`, `PATIENT`.

Example login request:

```json
{
  "email": "meera.kapoor@smartclinic.local",
  "password": "Password123!"
}
```

Example appointment booking request:

```json
{
  "doctorId": 1,
  "appointmentTime": "2026-07-01T09:00:00",
  "reason": "Follow-up consultation"
}
```

`appointmentTime` must be in the future. Appointments last 30 minutes. Back-to-back bookings are allowed; overlapping active bookings are rejected. Cancelled appointments free the slot.

## API endpoints

Public:

- `POST /api/auth/register`
- `POST /api/auth/login`

Authenticated:

- `GET /api/doctors`
- `GET /api/doctors/{id}`
- `GET /api/doctors/speciality/{specialityId}`
- `GET /api/doctors/{id}/availability`
- `POST /api/doctors` (`ADMIN`)
- `PUT /api/doctors/{id}` (`ADMIN`)
- `GET /api/patients/{id}`
- `PUT /api/patients/{id}`
- `POST /api/appointments`
- `GET /api/appointments`
- `GET /api/appointments/{id}`
- `GET /api/appointments/patient/{patientId}`
- `GET /api/appointments/doctor/{doctorId}`
- `PUT /api/appointments/{id}/status`
- `PUT /api/appointments/{id}/cancel`
- `POST /api/prescriptions`
- `GET /api/prescriptions/{id}`
- `GET /api/prescriptions/appointment/{appointmentId}`

A fuller endpoint reference is in `docs/api-endpoints.md`.

## Database setup

After MySQL is installed:

```sql
SOURCE database/schema.sql;
SOURCE database/seed.sql;
SOURCE database/stored-procedures.sql;
```

`seed.sql` inserts exactly five patients. Local demo accounts use the password `Password123!`, stored only as a BCrypt hash.

MongoDB is used for `audit_logs`. If MongoDB is not running, registration, login, booking, and prescriptions still proceed, and the application logs that the audit event was not persisted. Audit persistence has not been verified in this environment.

## Build and test

```powershell
.\mvnw.cmd clean verify
```

Repository and API tests use in-memory H2. They do not prove that MySQL or MongoDB is reachable.

## Run

The application will not start until MySQL is available, `schema.sql` has been applied, and `JWT_SECRET` is set to at least 32 characters. `spring.jpa.hibernate.ddl-auto` is `validate`.

```powershell
.\mvnw.cmd spring-boot:run
```

Then open `http://localhost:8080/`.

## Academic integrity

Follow your Coursera / university rules for AI assistance. You are responsible for understanding, testing, and submitting the work.
