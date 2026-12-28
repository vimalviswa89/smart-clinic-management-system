# Smart Clinic Management System

Capstone project for a role-based clinic application with Admin, Doctor, and Patient portals.

Repository: https://github.com/vimalviswa89/smart-clinic-management-system

Phase 5 adds the Thymeleaf frontend for login, registration, and the three role portals. Docker and CI are not implemented yet.

## Current status

- Java 17, Spring Boot 3.5.16, Maven Wrapper
- JWT authentication and REST APIs from Phase 4
- Thymeleaf pages, CSS, and vanilla JavaScript for Admin, Doctor, and Patient portals
- MySQL is required to start the application; MongoDB is required only for persisted audit logs
- MySQL and MongoDB are not installed on the current machine, so live database integration and browser walkthroughs have not been verified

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

1. Open `/login` or `/register`.
2. The page calls `POST /api/auth/login` or `POST /api/auth/register`.
3. The JWT is stored in `sessionStorage` and in a `clinic_token` cookie so page navigations can be authorized.
4. Protected API calls send `Authorization: Bearer <token>`.
5. After login, users are redirected to `/admin/dashboard`, `/doctor/dashboard`, or `/patient/dashboard`.
6. Logout clears the token and returns to `/login`. Expired or invalid tokens do the same.

Supported roles: `ADMIN`, `DOCTOR`, `PATIENT`. Patient self-registration cannot create an admin or doctor account.

Demo accounts from `database/seed.sql` use the password `Password123!`:

- Admin: `admin@smartclinic.local`
- Doctor: `ananya.rao@smartclinic.local`
- Patient: `meera.kapoor@smartclinic.local`

## Portals

- Admin: dashboard, doctors, add/edit doctor, patients, appointments, status updates
- Doctor: dashboard, assigned appointments, patient details, status updates, prescriptions
- Patient: dashboard, doctor search, doctor details and availability, booking, appointments, cancellation, prescriptions, profile

Page routes are protected by role. API authorization from Phase 4 still applies.

## API endpoints

Public:

- `POST /api/auth/register`
- `POST /api/auth/login`

Authenticated additions used by the UI:

- `GET /api/auth/me`
- `GET /api/patients` (`ADMIN`)
- `GET /api/specialities`
- `GET /api/prescriptions`

The full Phase 4 list remains in `docs/api-endpoints.md`.

## Database setup

After MySQL is installed:

```sql
SOURCE database/schema.sql;
SOURCE database/seed.sql;
SOURCE database/stored-procedures.sql;
```

`seed.sql` inserts exactly five patients.

MongoDB is used for `audit_logs`. If MongoDB is not running, registration, login, booking, and prescriptions still proceed, and the application logs that the audit event was not persisted.

## Build and test

```powershell
.\mvnw.cmd clean verify
```

Repository, API, and page tests use in-memory H2. They do not prove that MySQL or MongoDB is reachable, and they are not a substitute for a browser walkthrough.

## Run

The application will not start until MySQL is available, `schema.sql` has been applied, and `JWT_SECRET` is set to at least 32 characters. `spring.jpa.hibernate.ddl-auto` is `validate`.

```powershell
.\mvnw.cmd spring-boot:run
```

Then open `http://localhost:8080/`.

## Academic integrity

Follow your Coursera / university rules for AI assistance. You are responsible for understanding, testing, and submitting the work.
