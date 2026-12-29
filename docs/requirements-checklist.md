# Capstone Requirements Checklist

Status key: `planned` | `implemented` | `verified`. Verification requires a real command, screenshot, or SQL/cURL output. Do not mark verified from file existence alone.

The numbered items below follow the evidence list you provided. Map them to the official 26 Coursera questions when you open the graded quiz; question wording can differ slightly from this list.

| # | Requirement | Project location | Status | Evidence |
| --- | --- | --- | --- | --- |
| 1 | Public GitHub links to source files | https://github.com/vimalviswa89/smart-clinic-management-system | implemented | https://github.com/vimalviswa89/smart-clinic-management-system ; Phase 7 files are local until a later commit/push |
| 2 | User stories | `docs/user-stories.md` | planned | File + your review |
| 3 | MySQL database schema | `database/schema.sql` | implemented | SQL file written; `SHOW TABLES` not run because MySQL is not installed |
| 4 | `Doctor.java` | `src/main/java/com/smartclinic/entity/Doctor.java` | implemented | Source present; GitHub file link available after push |
| 5 | `Appointment.java` | `src/main/java/com/smartclinic/entity/Appointment.java` | implemented | Source present |
| 6 | `DoctorController.java` | `src/main/java/com/smartclinic/controller/DoctorController.java` | implemented | Source present; live cURL not run |
| 7 | `AppointmentService.java` | `src/main/java/com/smartclinic/service/AppointmentService.java` | implemented | H2 API tests cover booking, overlap, cancel, and status rules |
| 8 | `PrescriptionController.java` | `src/main/java/com/smartclinic/controller/PrescriptionController.java` | implemented | Source present; live cURL not run |
| 9 | `PatientRepository.java` | `src/main/java/com/smartclinic/repository/PatientRepository.java` | implemented | H2 repository tests passed |
| 10 | `TokenService.java` | `src/main/java/com/smartclinic/security/TokenService.java` | implemented | Token generation/validation unit tests passed |
| 11 | `DoctorService.java` | `src/main/java/com/smartclinic/service/DoctorService.java` | implemented | Admin create-doctor API test passed |
| 12 | Dockerfile | `Dockerfile` | implemented | File written; image build not run because Docker is not installed |
| 13 | GitHub Actions workflow | `.github/workflows/ci.yml` | implemented | Workflow written; no GitHub Actions run has been observed from this workspace |
| 14 | Admin login screenshot | Running UI | implemented | Login page and admin portal exist; screenshot still needed after MySQL is available |
| 15 | Doctor login screenshot | Running UI | implemented | Login page and doctor portal exist; screenshot still needed after MySQL is available |
| 16 | Patient login screenshot | Running UI | implemented | Login page and patient portal exist; screenshot still needed after MySQL is available |
| 17 | Admin adding a doctor screenshot | Running UI | implemented | Admin doctor form exists; screenshot still needed after MySQL is available |
| 18 | Patient searching for a doctor screenshot | Running UI | implemented | Patient doctor search page exists; screenshot still needed after MySQL is available |
| 19 | Doctor viewing appointments screenshot | Running UI | implemented | Doctor appointments page exists; screenshot still needed after MySQL is available |
| 20 | MySQL `SHOW TABLES` output | Local MySQL | planned | Your SQL client output |
| 21 | Exactly five Patient table records | `database/seed.sql` | implemented | Seed script contains 5 patient rows; `SELECT` not run |
| 22 | Stored procedure 1 output | `GetDailyAppointmentReportByDoctor` | implemented | Procedure SQL written; `CALL` not run |
| 23 | Stored procedure 2 output | `GetDoctorWithMostPatientsByMonth` | implemented | Procedure SQL written; `CALL` not run |
| 24 | Stored procedure 3 output | `GetDoctorWithMostPatientsByYear` | implemented | Procedure SQL written; `CALL` not run |
| 25 | cURL command output 1 | REST API | planned | Your terminal output after the app is running against MySQL |
| 26 | cURL command outputs 2 and 3 | REST API | planned | Your terminal output after the app is running against MySQL |

## Mapping requested for Questions 2, 3, 4 and 8

| Question | Phase 5 mapping |
| --- | --- |
| 2 User stories | Still planned in `docs/user-stories.md`. |
| 3 MySQL schema | `database/schema.sql` |
| 4 `Doctor.java` | `src/main/java/com/smartclinic/entity/Doctor.java` |
| 8 `PrescriptionController.java` | `src/main/java/com/smartclinic/controller/PrescriptionController.java` |

## Phase 5 requirements

| Requirement | Status | Notes |
| --- | --- | --- |
| Login and registration pages | implemented | Public `/login` and `/register` call the existing auth APIs |
| Role dashboards and shared layout | implemented | Admin, doctor, and patient portals with sidebar, header, and logout |
| Admin doctor/patient/appointment pages | implemented | Includes add/edit doctor and appointment status updates |
| Doctor appointments, patients, prescriptions | implemented | Doctors can update status and create prescriptions |
| Patient search, booking, cancel, prescriptions | implemented | Booking uses doctor availability and recurring times |
| JWT stored for page and API calls | implemented | `sessionStorage` plus `clinic_token` cookie; APIs still receive Bearer headers |
| Role-protected pages | implemented | Unauthenticated portal pages redirect to `/login` |
| Phase 5 tests | verified | `.\mvnw.cmd test` → `Tests run: 41, Failures: 0, Errors: 0, Skipped: 0` |
| Browser walkthrough | planned | App did not start here: `JWT_SECRET` was unset and MySQL is not installed |
| Live MySQL/MongoDB run | planned | Databases are not installed on this machine |

## Phase 5 verification

| Check | Result |
| --- | --- |
| Maven compile | Succeeded as part of `.\mvnw.cmd test` |
| Unit, repository, API, and page tests | `Tests run: 41, Failures: 0, Errors: 0, Skipped: 0` |
| Template rendering | Public and authenticated portal pages returned the expected Thymeleaf views in MockMvc |
| Browser UI | Not performed; the application did not start without `JWT_SECRET` and MySQL |
| MySQL | Not executed |
| MongoDB audit persistence | Not executed |

## Phase 4 requirements

| Requirement | Status | Notes |
| --- | --- | --- |
| Register and login | implemented | Public `/api/auth/register` and `/api/auth/login` |
| BCrypt password hashing | implemented | Hashes are not returned in API responses |
| JWT generation, validation, and filter | implemented | Secret and expiry come from `JWT_SECRET` and `JWT_EXPIRATION_MS` |
| Role-based authorization | implemented | `ADMIN`, `DOCTOR`, `PATIENT` |
| Patients cannot self-register as admin | implemented | Non-patient roles are rejected |
| DTOs and Jakarta Validation | implemented | `@Future` is on `AppointmentRequest`, not `Appointment` |
| Doctor, appointment, and prescription services | implemented | Ownership checks included |
| REST controllers listed in the assignment | implemented | `AdminController` also exposes admin doctor create/update |
| Centralized exception handling | implemented | 400/401/403/404/409 JSON errors |
| Audit logging | implemented | Writes to MongoDB when available; failures are logged and not treated as success |
| Phase 4 tests | verified | `.\mvnw.cmd test` → `Tests run: 37, Failures: 0, Errors: 0, Skipped: 0` |
| Live MySQL/MongoDB run | planned | Databases are not installed on this machine |

## Phase 4 verification

| Check | Result |
| --- | --- |
| Maven compile | Succeeded as part of `.\mvnw.cmd test` |
| Unit, repository, and API tests | `Tests run: 37, Failures: 0, Errors: 0, Skipped: 0` |
| H2 API flows | Registration, login, authorization, booking, cancellation, and prescriptions |
| MySQL | Not executed |
| MongoDB audit persistence | Not executed |

## Phase 3 verification

| Check | Result |
| --- | --- |
| Maven compile | Succeeded as part of `.\mvnw.cmd test` |
| Unit/repository tests | Phase 3 review run: `Tests run: 20, Failures: 0, Errors: 0, Skipped: 0` |
| H2 JPA mapping | Hibernate created the entity tables during `@DataJpaTest` |
| MySQL scripts | Written and reviewed for table/column consistency; not executed |
| MongoDB | `AuditLog` compiled; no MongoDB connection was attempted |

## Phase 6 requirements

| Requirement | Status | Notes |
| --- | --- | --- |
| Dockerfile | implemented | Multi-stage Java 17 build; exposes 8080; config via environment variables |
| Docker Compose | implemented | App, MySQL 8, MongoDB, volumes, env vars, MySQL health check |
| `.env.example` | implemented | Placeholders only; Compose reads `.env` |
| GitHub Actions CI | implemented | `.github/workflows/ci.yml` runs tests, packages the JAR, and builds the image |
| Docker image/container validation | planned | Docker is not installed on this machine |
| GitHub Actions run | planned | Workflow has not been pushed or observed on GitHub |

## Phase 6 verification

| Check | Result |
| --- | --- |
| Maven test | `.\mvnw.cmd test` → `Tests run: 41, Failures: 0, Errors: 0, Skipped: 0` |
| Maven package | `.\mvnw.cmd package` → `BUILD SUCCESS`; JAR `target/smart-clinic-0.0.1-SNAPSHOT.jar` |
| Docker | Not installed; Dockerfile and Compose were inspected only |
| GitHub Actions | Not run |

## Coursera evidence still required

Capture these yourself after MySQL, MongoDB, and the application are running. Do not use invented output.

| Evidence | Where to get it | Status |
| --- | --- | --- |
| GitHub source repository link | https://github.com/vimalviswa89/smart-clinic-management-system | implemented |
| Dockerfile | `Dockerfile` | implemented |
| GitHub Actions workflow | `.github/workflows/ci.yml` | implemented |
| MySQL table list | `SHOW TABLES;` in `database/evidence-queries.sql` | planned |
| Exactly five patient records | `SELECT` in `database/evidence-queries.sql` | planned |
| Daily appointment report output | `CALL GetDailyAppointmentReportByDoctor('2026-06-15');` | planned |
| Monthly most-patients output | `CALL GetDoctorWithMostPatientsByMonth(6, 2026);` | planned |
| Yearly most-patients output | `CALL GetDoctorWithMostPatientsByYear(2026);` | planned |
| Admin login screenshot | `/login` then admin dashboard | planned |
| Doctor login screenshot | `/login` then doctor dashboard | planned |
| Patient login screenshot | `/login` then patient dashboard | planned |
| Working application screenshots | Admin add doctor, patient doctor search, doctor appointments | planned |
| API cURL requests and actual responses | Login and at least two protected endpoints | planned |
| MongoDB audit document | `db.audit_logs.find()` after login | planned |

## Phase 7 verification

| Check | Result |
| --- | --- |
| SQL scripts inspected | `schema.sql`, `seed.sql`, `stored-procedures.sql` |
| Seed patient rows in script | 5 `INSERT` patient rows |
| Stored procedures in script | 3 procedures; month/year reports use `COUNT(DISTINCT patient_id)` |
| MySQL execution | Not run; `mysql` is not installed |
| MongoDB execution | Not run; `mongosh` is not installed |
| Setup guide | `docs/database-setup.md` |
| Evidence query file | `database/evidence-queries.sql` |
