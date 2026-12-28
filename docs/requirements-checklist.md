# Capstone Requirements Checklist

Status key: `planned` | `implemented` | `verified`. Verification requires a real command, screenshot, or SQL/cURL output. Do not mark verified from file existence alone.

The numbered items below follow the evidence list you provided. Map them to the official 26 Coursera questions when you open the graded quiz; question wording can differ slightly from this list.

| # | Requirement | Project location | Status | Evidence |
| --- | --- | --- | --- | --- |
| 1 | Public GitHub links to source files | https://github.com/vimalviswa89/smart-clinic-management-system | implemented | Repo is public; Phase 4 files are local until a later commit/push |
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
| 12 | Dockerfile | `Dockerfile` | planned | File; build only after Docker install |
| 13 | GitHub Actions workflow | `.github/workflows/backend-ci.yml` | planned | File + Actions run after push |
| 14 | Admin login screenshot | Running UI | planned | Your screenshot |
| 15 | Doctor login screenshot | Running UI | planned | Your screenshot |
| 16 | Patient login screenshot | Running UI | planned | Your screenshot |
| 17 | Admin adding a doctor screenshot | Running UI | planned | Your screenshot |
| 18 | Patient searching for a doctor screenshot | Running UI | planned | Your screenshot |
| 19 | Doctor viewing appointments screenshot | Running UI | planned | Your screenshot |
| 20 | MySQL `SHOW TABLES` output | Local MySQL | planned | Your SQL client output |
| 21 | Exactly five Patient table records | `database/seed.sql` | implemented | Seed script contains 5 patient rows; `SELECT` not run |
| 22 | Stored procedure 1 output | `GetDailyAppointmentReportByDoctor` | implemented | Procedure SQL written; `CALL` not run |
| 23 | Stored procedure 2 output | `GetDoctorWithMostPatientsByMonth` | implemented | Procedure SQL written; `CALL` not run |
| 24 | Stored procedure 3 output | `GetDoctorWithMostPatientsByYear` | implemented | Procedure SQL written; `CALL` not run |
| 25 | cURL command output 1 | REST API | planned | Your terminal output after the app is running against MySQL |
| 26 | cURL command outputs 2 and 3 | REST API | planned | Your terminal output after the app is running against MySQL |

## Mapping requested for Questions 2, 3, 4 and 8

| Question | Phase 4 mapping |
| --- | --- |
| 2 User stories | Still planned in `docs/user-stories.md`. |
| 3 MySQL schema | `database/schema.sql` |
| 4 `Doctor.java` | `src/main/java/com/smartclinic/entity/Doctor.java` |
| 8 `PrescriptionController.java` | `src/main/java/com/smartclinic/controller/PrescriptionController.java` |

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
