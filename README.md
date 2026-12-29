# Smart Clinic Management System

Capstone project for a role-based clinic application with Admin, Doctor, and Patient portals.

Repository: https://github.com/vimalviswa89/smart-clinic-management-system

Phase 6 adds Docker, Docker Compose, and a GitHub Actions CI workflow. Existing clinic features were not redesigned.

## Current status

- Java 17, Spring Boot 3.5.16, Maven Wrapper
- JWT authentication, REST APIs, and Thymeleaf portals
- Dockerfile, `docker-compose.yml`, and `.github/workflows/ci.yml`
- MySQL is required to start the application; MongoDB is required only for persisted audit logs
- Docker is not installed on the current machine, so containers were not started here
- GitHub Actions has not been run from this workspace

## Prerequisites

Local run:

- JDK 17
- MySQL 8.x
- MongoDB 8.x, if audit logs should be stored
- Git

Docker run:

- Docker Engine
- Docker Compose v2

Maven does not need to be installed globally. Use `mvnw.cmd` on Windows.

## Configure

1. Copy `.env.example` to `.env`.
2. Replace the placeholder passwords and `JWT_SECRET`.
3. For a host-run app, export those values in your shell. Spring Boot does not load `.env` automatically.
4. Docker Compose reads `.env` from the project directory.

Required JWT settings:

| Variable | Purpose |
| --- | --- |
| `JWT_SECRET` | HMAC signing key. Must be at least 32 characters. |
| `JWT_EXPIRATION_MS` | Token lifetime in milliseconds. Default `86400000` (24 hours). |

Do not commit `.env`. The example file contains placeholders only.

Example (PowerShell, host-run app):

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

## Database setup

Full Windows instructions are in `docs/database-setup.md`. After MySQL is installed locally:

```sql
SOURCE database/schema.sql;
SOURCE database/seed.sql;
SOURCE database/stored-procedures.sql;
```

Then run `database/evidence-queries.sql` and keep the real output. `seed.sql` inserts exactly five patients. These scripts have not been executed in the current environment because MySQL is not installed.

When Docker Compose starts MySQL for the first time, it mounts those same scripts into `/docker-entrypoint-initdb.d`. They run only on an empty MySQL volume.

MongoDB is used for `audit_logs`. If MongoDB is not running, registration, login, booking, and prescriptions still proceed, and the application logs that the audit event was not persisted.

## Build and test

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Repository, API, and page tests use in-memory H2. They do not prove that MySQL, MongoDB, or Docker is reachable.

## Run locally

The application will not start until MySQL is available, `schema.sql` has been applied, and `JWT_SECRET` is set to at least 32 characters. `spring.jpa.hibernate.ddl-auto` is `validate`.

```powershell
.\mvnw.cmd spring-boot:run
```

Then open `http://localhost:8080/`.

## Run with Docker Compose

1. Install Docker Engine and Docker Compose.
2. Copy `.env.example` to `.env` and set real local values.
3. Start the stack:

```powershell
docker compose up --build
```

The app waits until MySQL reports healthy. Then open `http://localhost:8080/`.

Stop containers:

```powershell
docker compose down
```

Stop containers and delete volumes:

```powershell
docker compose down -v
```

Inspect application logs:

```powershell
docker compose logs -f app
```

## GitHub Actions

`.github/workflows/ci.yml` runs on pushes and pull requests to `master`. It:

1. Checks out the repository
2. Sets up Java 17 with Maven caching
3. Runs `./mvnw test`
4. Builds the Spring Boot JAR
5. Builds the Docker image

The workflow fails if tests fail. It does not deploy to a cloud provider. A successful GitHub run has not been observed from this workspace.

## Academic integrity

Follow your Coursera / university rules for AI assistance. You are responsible for understanding, testing, and submitting the work.
