# Capstone Requirements Checklist

Status key: `planned` | `implemented` | `verified`. Verification requires a real command, screenshot, or SQL/cURL output. Do not mark verified from file existence alone.

The numbered items below follow the evidence list you provided. Map them to the official 26 Coursera questions when you open the graded quiz; question wording can differ slightly from this list.

| # | Requirement | Project location | Status | Evidence |
| --- | --- | --- | --- | --- |
| 1 | Public GitHub links to source files | GitHub repo (not created yet) | planned | Public URLs after you push |
| 2 | User stories | `docs/user-stories.md` | planned | File + your review |
| 3 | MySQL database schema | `database/schema.sql`, `docs/database-design.md` | planned | SQL file + `SHOW TABLES` |
| 4 | `Doctor.java` | `src/main/java/com/smartclinic/entity/Doctor.java` | planned | Source + GitHub link |
| 5 | `Appointment.java` | `src/main/java/com/smartclinic/entity/Appointment.java` | planned | Source + GitHub link |
| 6 | `DoctorController.java` | `src/main/java/com/smartclinic/controller/DoctorController.java` | planned | Source + GitHub link |
| 7 | `AppointmentService.java` | `src/main/java/com/smartclinic/service/AppointmentService.java` | planned | Source + GitHub link |
| 8 | `PrescriptionController.java` | `src/main/java/com/smartclinic/controller/PrescriptionController.java` | planned | Source + GitHub link |
| 9 | `PatientRepository.java` | `src/main/java/com/smartclinic/repository/PatientRepository.java` | planned | Source + GitHub link |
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
| 21 | Exactly five Patient table records | `database/seed.sql` | planned | `SELECT` output with 5 rows |
| 22 | Stored procedure 1 output | `GetDailyAppointmentReportByDoctor` | planned | `CALL` output |
| 23 | Stored procedure 2 output | `GetDoctorWithMostPatientsByMonth` | planned | `CALL` output |
| 24 | Stored procedure 3 output | `GetDoctorWithMostPatientsByYear` | planned | `CALL` output |
| 25 | cURL command output 1 | REST API | planned | Your terminal output |
| 26 | cURL command outputs 2 and 3 | REST API | planned | Your terminal output |

## Phase 2 verification (this session)

| Check | Result |
| --- | --- |
| Maven compile | `.\mvnw.cmd test` compiled successfully |
| Smoke unit test | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` |
| Package | `target\smart-clinic-0.0.1-SNAPSHOT.jar` created |
| App startup | Not verified: MySQL and MongoDB are not installed |
