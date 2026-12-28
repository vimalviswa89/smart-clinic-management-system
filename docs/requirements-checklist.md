# Capstone Requirements Checklist

Status key: `planned` | `implemented` | `verified`. Verification requires a real command, screenshot, or SQL/cURL output. Do not mark verified from file existence alone.

The numbered items below follow the evidence list you provided. Map them to the official 26 Coursera questions when you open the graded quiz; question wording can differ slightly from this list.

| # | Requirement | Project location | Status | Evidence |
| --- | --- | --- | --- | --- |
| 1 | Public GitHub links to source files | https://github.com/vimalviswa89/smart-clinic-management-system | implemented | Repo is public; file URLs still need to be copied into the quiz |
| 2 | User stories | `docs/user-stories.md` | planned | File + your review |
| 3 | MySQL database schema | `database/schema.sql` | implemented | SQL file written; `SHOW TABLES` not run because MySQL is not installed |
| 4 | `Doctor.java` | `src/main/java/com/smartclinic/entity/Doctor.java` | implemented | Source present; GitHub file link available after push |
| 5 | `Appointment.java` | `src/main/java/com/smartclinic/entity/Appointment.java` | implemented | Source present |
| 6 | `DoctorController.java` | `src/main/java/com/smartclinic/controller/DoctorController.java` | planned | Source + GitHub link |
| 7 | `AppointmentService.java` | `src/main/java/com/smartclinic/service/AppointmentService.java` | planned | Source + GitHub link |
| 8 | `PrescriptionController.java` | `src/main/java/com/smartclinic/controller/PrescriptionController.java` | planned | Source + GitHub link |
| 9 | `PatientRepository.java` | `src/main/java/com/smartclinic/repository/PatientRepository.java` | implemented | H2 repository tests passed |
| 10 | `TokenService.java` | `src/main/java/com/smartclinic/security/TokenService.java` | planned | Source + GitHub link |
| 11 | `DoctorService.java` | `src/main/java/com/smartclinic/service/DoctorService.java` | planned | Source + GitHub link |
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
| 25 | cURL command output 1 | REST API | planned | Your terminal output |
| 26 | cURL command outputs 2 and 3 | REST API | planned | Your terminal output |

## Mapping requested for Questions 2, 3, 4 and 8

| Question | Phase 3 mapping |
| --- | --- |
| 2 User stories | Not part of Phase 3. Still planned in `docs/user-stories.md`. |
| 3 MySQL schema | `database/schema.sql` |
| 4 `Doctor.java` | `src/main/java/com/smartclinic/entity/Doctor.java` |
| 8 `PrescriptionController.java` | Not part of Phase 3. `Prescription.java` and `PrescriptionRepository` exist; the controller is Phase 4. |

## Phase 3 verification

| Check | Result |
| --- | --- |
| Maven compile | Succeeded as part of `.\mvnw.cmd test` |
| Unit/repository tests | `Tests run: 12, Failures: 0, Errors: 0, Skipped: 0` |
| H2 JPA mapping | Hibernate created the entity tables during `@DataJpaTest` |
| MySQL scripts | Written and reviewed for table/column consistency; not executed |
| MongoDB | `AuditLog` compiled; no MongoDB connection was attempted |
