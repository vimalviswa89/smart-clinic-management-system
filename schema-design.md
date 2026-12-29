# Smart Clinic Management System — MySQL Schema Design

This document describes the relational database used by the Smart Clinic Management System. The design is taken from `database/schema.sql`, the JPA entity classes, the Spring Data repositories, and `database/stored-procedures.sql`. MongoDB audit documents are outside this MySQL schema and are not modelled here.

## 1. Database overview and purpose

The MySQL database is named `smart_clinic`. It is created with character set `utf8mb4` and collation `utf8mb4_unicode_ci`. All tables use the InnoDB engine.

The schema stores:

- login accounts and roles
- doctor and patient profiles
- medical specialities
- recurring doctor times and date-specific availability windows
- appointments and prescriptions

The Spring Boot application starts with Hibernate `ddl-auto=validate`. The SQL script is therefore the authoritative MySQL definition. Hibernate maps the same tables, with one documented exception: `appointments.active_slot_key` exists in MySQL and is not mapped on the `Appointment` entity.

Administrators are stored only in `users`. A doctor profile requires a `users` row and a `doctors` row. A patient profile requires a `users` row and a `patients` row.

## 2. Existing MySQL tables

| Table | Purpose |
| --- | --- |
| `users` | Authentication accounts, password hashes, roles, and enabled flag |
| `specialities` | Clinical speciality catalogue |
| `doctors` | Doctor profiles linked to a user and a speciality |
| `doctor_availability_times` | Recurring clock times for a doctor |
| `doctor_availability` | Date-specific availability windows for a doctor |
| `patients` | Patient profiles linked to a user |
| `patient_allergies` | Allergy values belonging to a patient |
| `appointments` | Bookings between one doctor and one patient |
| `prescriptions` | Medication records linked to an appointment, doctor, and patient |

No other MySQL tables are defined in `database/schema.sql`.

## 3. Tables, columns, keys, and types

### 3.1 `users`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | NOT NULL | Primary key, `AUTO_INCREMENT` | Surrogate key |
| `email` | `VARCHAR(120)` | NOT NULL | Unique (`uk_users_email`) | Login identifier |
| `password_hash` | `VARCHAR(100)` | NOT NULL | | BCrypt hash; plaintext passwords are not stored |
| `role` | `VARCHAR(20)` | NOT NULL | Check `chk_users_role` | `ADMIN`, `DOCTOR`, or `PATIENT` |
| `enabled` | `TINYINT(1)` | NOT NULL | Default `1` | Account enabled flag |
| `created_at` | `TIMESTAMP(6)` | NOT NULL | | Set on insert |
| `updated_at` | `TIMESTAMP(6)` | NOT NULL | | Set on insert and update |

JPA mapping: `User`, with `Role` stored as a string.

### 3.2 `specialities`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | NOT NULL | Primary key, `AUTO_INCREMENT` | Surrogate key |
| `name` | `VARCHAR(80)` | NOT NULL | Unique (`uk_specialities_name`) | Speciality name |
| `description` | `VARCHAR(255)` | NULL | | Optional description |
| `created_at` | `TIMESTAMP(6)` | NOT NULL | | |
| `updated_at` | `TIMESTAMP(6)` | NOT NULL | | |

JPA mapping: `Speciality`. `SpecialityRepository.findByNameIgnoreCase` looks up by name.

### 3.3 `doctors`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | NOT NULL | Primary key, `AUTO_INCREMENT` | Surrogate key |
| `user_id` | `BIGINT` | NOT NULL | Unique (`uk_doctors_user`); FK `fk_doctors_user` → `users(id)` | One doctor profile per user |
| `name` | `VARCHAR(120)` | NOT NULL | | Display name |
| `email` | `VARCHAR(120)` | NOT NULL | Unique (`uk_doctors_email`) | Doctor contact email |
| `phone` | `VARCHAR(20)` | NOT NULL | | Not declared unique |
| `speciality_id` | `BIGINT` | NOT NULL | FK `fk_doctors_speciality` → `specialities(id)` | Required speciality |
| `active` | `TINYINT(1)` | NOT NULL | Default `1` | Inactive doctors are excluded from several searches |
| `created_at` | `TIMESTAMP(6)` | NOT NULL | | |
| `updated_at` | `TIMESTAMP(6)` | NOT NULL | | |

Indexes: `idx_doctors_speciality`, `idx_doctors_name`, `idx_doctors_active`.

JPA mapping: `Doctor` has `@OneToOne` to `User` and `@ManyToOne` to `Speciality`. Recurring times are an `@ElementCollection` stored in `doctor_availability_times`.

### 3.4 `doctor_availability_times`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `doctor_id` | `BIGINT` | NOT NULL | Composite primary key; FK `fk_doctor_availability_times_doctor` → `doctors(id)` `ON DELETE CASCADE` | Owning doctor |
| `available_time` | `TIME` | NOT NULL | Composite primary key | Recurring clock time |

Primary key: `(doctor_id, available_time)`.

This table stores the recurring hours described on `Doctor.availabilityTimes`. It is not a date-specific calendar.

### 3.5 `doctor_availability`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | NOT NULL | Primary key, `AUTO_INCREMENT` | Surrogate key |
| `doctor_id` | `BIGINT` | NOT NULL | FK `fk_doctor_availability_doctor` → `doctors(id)` | Owning doctor |
| `available_date` | `DATE` | NOT NULL | Part of unique key `uk_doctor_availability_slot` | Calendar date |
| `start_time` | `TIME` | NOT NULL | Part of unique key `uk_doctor_availability_slot` | Window start |
| `end_time` | `TIME` | NOT NULL | Check `chk_doctor_availability_window`: `end_time > start_time` | Window end |
| `slot_duration_minutes` | `INT` | NOT NULL | Default `30`; check `chk_doctor_availability_slot`: between 10 and 120 | Slot length for that window |
| `created_at` | `TIMESTAMP(6)` | NOT NULL | | |
| `updated_at` | `TIMESTAMP(6)` | NOT NULL | | |

Unique constraint: `(doctor_id, available_date, start_time)`.

Index: `idx_doctor_availability_date`.

JPA mapping: `DoctorAvailability`. `DoctorAvailabilityRepository` finds windows by doctor and date, or by date alone. `DoctorRepository` joins this table when searching active doctors by `availableDate`.

### 3.6 `patients`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | NOT NULL | Primary key, `AUTO_INCREMENT` | Surrogate key |
| `user_id` | `BIGINT` | NOT NULL | Unique (`uk_patients_user`); FK `fk_patients_user` → `users(id)` | One patient profile per user |
| `name` | `VARCHAR(120)` | NOT NULL | | Display name |
| `email` | `VARCHAR(120)` | NOT NULL | Unique (`uk_patients_email`) | Patient contact email |
| `phone` | `VARCHAR(20)` | NOT NULL | Unique (`uk_patients_phone`) | Patient phone |
| `date_of_birth` | `DATE` | NULL | | Optional |
| `gender` | `VARCHAR(20)` | NULL | | Optional |
| `address` | `VARCHAR(255)` | NULL | | Optional |
| `created_at` | `TIMESTAMP(6)` | NOT NULL | | |
| `updated_at` | `TIMESTAMP(6)` | NOT NULL | | |

Index: `idx_patients_name`.

JPA mapping: `Patient` has `@OneToOne` to `User`. Allergies are an `@ElementCollection` stored in `patient_allergies`. `PatientRepository` looks up by email, user id, phone, or email-or-phone.

### 3.7 `patient_allergies`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `patient_id` | `BIGINT` | NOT NULL | Composite primary key; FK `fk_patient_allergies_patient` → `patients(id)` `ON DELETE CASCADE` | Owning patient |
| `allergy` | `VARCHAR(80)` | NOT NULL | Composite primary key | Allergy value |

Primary key: `(patient_id, allergy)`.

### 3.8 `appointments`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | NOT NULL | Primary key, `AUTO_INCREMENT` | Surrogate key |
| `doctor_id` | `BIGINT` | NOT NULL | FK `fk_appointments_doctor` → `doctors(id)` | Booked doctor |
| `patient_id` | `BIGINT` | NOT NULL | FK `fk_appointments_patient` → `patients(id)` | Booked patient |
| `appointment_time` | `DATETIME(6)` | NOT NULL | | Start of the visit |
| `status` | `VARCHAR(20)` | NOT NULL | Check `chk_appointments_status` | `SCHEDULED`, `COMPLETED`, `CANCELLED`, or `NO_SHOW` |
| `reason` | `VARCHAR(255)` | NULL | | Optional visit reason |
| `created_at` | `TIMESTAMP(6)` | NOT NULL | | |
| `updated_at` | `TIMESTAMP(6)` | NOT NULL | | |
| `active_slot_key` | `VARCHAR(80)` | NULL allowed | Unique (`uk_active_doctor_appointment_slot`); stored generated column | `NULL` when `status = 'CANCELLED'`; otherwise `doctor_id`, `#`, and formatted `appointment_time` |

Indexes: `idx_appointments_patient`, `idx_appointments_time`, `idx_appointments_status`.

JPA mapping: `Appointment` has `@ManyToOne` to `Doctor` and `@ManyToOne` to `Patient`. Status is `AppointmentStatus` stored as a string. `active_slot_key` is not mapped on the entity. Hibernate `ddl-auto=validate` ignores this extra database column.

### 3.9 `prescriptions`

| Column | Type | Null | Key / constraint | Notes |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | NOT NULL | Primary key, `AUTO_INCREMENT` | Surrogate key |
| `appointment_id` | `BIGINT` | NOT NULL | FK `fk_prescriptions_appointment` → `appointments(id)` | Linked appointment; not unique |
| `doctor_id` | `BIGINT` | NOT NULL | FK `fk_prescriptions_doctor` → `doctors(id)` | Prescribing doctor |
| `patient_id` | `BIGINT` | NOT NULL | FK `fk_prescriptions_patient` → `patients(id)` | Receiving patient |
| `medication` | `VARCHAR(120)` | NOT NULL | | Medication name |
| `dosage` | `VARCHAR(80)` | NOT NULL | | Dosage text |
| `instructions` | `VARCHAR(500)` | NOT NULL | | Instructions |
| `created_at` | `TIMESTAMP(6)` | NOT NULL | | No `updated_at` column |

Indexes: `idx_prescriptions_patient`, `idx_prescriptions_doctor`.

JPA mapping: `Prescription` has `@ManyToOne` to `Appointment`, `Doctor`, and `Patient`. `PrescriptionRepository.findByAppointmentId` returns a list, which matches the absence of a unique constraint on `appointment_id`.

## 4. Relationships

### 4.1 Users, doctors, and patients

- `doctors.user_id` references `users.id` and is unique. One user may have at most one doctor profile. One doctor profile belongs to exactly one user.
- `patients.user_id` references `users.id` and is unique. One user may have at most one patient profile. One patient profile belongs to exactly one user.
- A `users` row with role `ADMIN` has neither a doctor profile nor a patient profile in the seed design.

The schema does not add a check constraint that `doctors.user_id` must belong to a `DOCTOR` user, or that `patients.user_id` must belong to a `PATIENT` user. Role enforcement is an application concern on `users.role`.

`users.email`, `doctors.email`, and `patients.email` are separate columns. Each is unique within its own table. The schema does not declare a foreign key or check that those email values are equal.

### 4.2 Specialities and doctors

- `doctors.speciality_id` references `specialities.id` and is required.
- One speciality may be assigned to many doctors.
- One doctor belongs to exactly one speciality.

### 4.3 Doctor availability

- `doctor_availability_times.doctor_id` references `doctors.id`. One doctor may have many recurring times. Each row belongs to one doctor. Deleting a doctor cascades to these rows.
- `doctor_availability.doctor_id` references `doctors.id`. One doctor may have many date-specific windows. Each window belongs to one doctor. This foreign key does not declare `ON DELETE CASCADE`.

These two tables serve different purposes. `doctor_availability_times` stores recurring clock times. `doctor_availability` stores a date, start time, end time, and slot duration.

### 4.4 Patients and allergies

- `patient_allergies.patient_id` references `patients.id`. One patient may have many allergy values. Each allergy row belongs to one patient. Deleting a patient cascades to allergy rows.

### 4.5 Appointments

- `appointments.doctor_id` references `doctors.id`. One doctor may have many appointments. Each appointment belongs to one doctor.
- `appointments.patient_id` references `patients.id`. One patient may have many appointments. Each appointment belongs to one patient.

`AppointmentRepository` lists appointments by doctor or by patient, ordered by `appointment_time`.

### 4.6 Prescriptions

- `prescriptions.appointment_id` references `appointments.id`. One appointment may have many prescriptions. Each prescription belongs to one appointment.
- `prescriptions.doctor_id` references `doctors.id`.
- `prescriptions.patient_id` references `patients.id`.

The database requires the three foreign keys. It does not add a check that `prescriptions.doctor_id` and `prescriptions.patient_id` match the linked appointment. `PrescriptionService` applies that matching rule when a prescription is created.

## 5. Relationship cardinalities

### One-to-one

| Relationship | Implementation |
| --- | --- |
| User to Doctor | `doctors.user_id` is `NOT NULL`, unique, and a foreign key to `users.id` |
| User to Patient | `patients.user_id` is `NOT NULL`, unique, and a foreign key to `users.id` |

These are optional on the user side: an administrator user has no doctor or patient row.

### One-to-many

| Parent | Child | Foreign key |
| --- | --- | --- |
| `specialities` | `doctors` | `doctors.speciality_id` |
| `doctors` | `doctor_availability_times` | `doctor_availability_times.doctor_id` |
| `doctors` | `doctor_availability` | `doctor_availability.doctor_id` |
| `patients` | `patient_allergies` | `patient_allergies.patient_id` |
| `doctors` | `appointments` | `appointments.doctor_id` |
| `patients` | `appointments` | `appointments.patient_id` |
| `appointments` | `prescriptions` | `prescriptions.appointment_id` |
| `doctors` | `prescriptions` | `prescriptions.doctor_id` |
| `patients` | `prescriptions` | `prescriptions.patient_id` |

### Many-to-many

The schema has no independent many-to-many join table such as a doctor-to-speciality association beyond `doctors.speciality_id`.

A many-to-many association between doctors and patients is implemented through `appointments`: one doctor can see many patients, and one patient can visit many doctors. Each appointment row stores one `doctor_id` and one `patient_id`.

`prescriptions` also connects doctors and patients, and additionally requires an appointment.

`doctor_availability_times` and `patient_allergies` are collection tables. They store repeating values for one parent row. They are not many-to-many relationships between two independent entity tables.

## 6. Referential integrity and constraints

### Foreign keys

| Constraint | Child column | Parent | Delete rule |
| --- | --- | --- | --- |
| `fk_doctors_user` | `doctors.user_id` | `users.id` | Default InnoDB restrict / no action |
| `fk_doctors_speciality` | `doctors.speciality_id` | `specialities.id` | Default InnoDB restrict / no action |
| `fk_doctor_availability_times_doctor` | `doctor_availability_times.doctor_id` | `doctors.id` | `ON DELETE CASCADE` |
| `fk_doctor_availability_doctor` | `doctor_availability.doctor_id` | `doctors.id` | Default InnoDB restrict / no action |
| `fk_patients_user` | `patients.user_id` | `users.id` | Default InnoDB restrict / no action |
| `fk_patient_allergies_patient` | `patient_allergies.patient_id` | `patients.id` | `ON DELETE CASCADE` |
| `fk_appointments_doctor` | `appointments.doctor_id` | `doctors.id` | Default InnoDB restrict / no action |
| `fk_appointments_patient` | `appointments.patient_id` | `patients.id` | Default InnoDB restrict / no action |
| `fk_prescriptions_appointment` | `prescriptions.appointment_id` | `appointments.id` | Default InnoDB restrict / no action |
| `fk_prescriptions_doctor` | `prescriptions.doctor_id` | `doctors.id` | Default InnoDB restrict / no action |
| `fk_prescriptions_patient` | `prescriptions.patient_id` | `patients.id` | Default InnoDB restrict / no action |

A parent row cannot be deleted while dependent appointment, prescription, doctor, patient, or availability-window rows still reference it, except for the two cascade collections.

### Unique constraints

| Constraint | Columns |
| --- | --- |
| `uk_users_email` | `users.email` |
| `uk_specialities_name` | `specialities.name` |
| `uk_doctors_user` | `doctors.user_id` |
| `uk_doctors_email` | `doctors.email` |
| `uk_patients_user` | `patients.user_id` |
| `uk_patients_email` | `patients.email` |
| `uk_patients_phone` | `patients.phone` |
| `uk_doctor_availability_slot` | `doctor_availability (doctor_id, available_date, start_time)` |
| `uk_active_doctor_appointment_slot` | `appointments.active_slot_key` |

### Check constraints

| Constraint | Rule |
| --- | --- |
| `chk_users_role` | `role IN ('ADMIN', 'DOCTOR', 'PATIENT')` |
| `chk_doctor_availability_window` | `end_time > start_time` |
| `chk_doctor_availability_slot` | `slot_duration_minutes BETWEEN 10 AND 120` |
| `chk_appointments_status` | `status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED', 'NO_SHOW')` |

### Generated uniqueness for active appointment slots

`active_slot_key` is `GENERATED ALWAYS ... STORED`:

- if `status = 'CANCELLED'`, the key is `NULL`
- otherwise the key is `CONCAT(doctor_id, '#', DATE_FORMAT(appointment_time, '%Y-%m-%d %H:%i:%s.%f'))`

MySQL unique indexes allow multiple `NULL` values. Cancelled appointments can therefore share a doctor and timestamp. Two non-cancelled appointments for the same doctor and the same `appointment_time` cannot share a key.

This unique key prevents two active rows with the **same start time**. Overlap of 30-minute intervals that start at different times is checked in `AppointmentService` using `AppointmentRepository.findActiveOverlapping`. The repository comment states that the query alone does not prevent concurrent inserts; booking uses a transaction and treats a duplicate-key error as a conflict.

## 7. Appointment status and scheduling design

### Status values

`AppointmentStatus` and `chk_appointments_status` allow:

| Status | Meaning in this schema |
| --- | --- |
| `SCHEDULED` | Active booking; occupies the slot |
| `COMPLETED` | Visit completed; still treated as non-cancelled for slot uniqueness |
| `CANCELLED` | Cancelled booking; `active_slot_key` is `NULL`, so the start time can be reused |
| `NO_SHOW` | Patient did not attend; still treated as non-cancelled for slot uniqueness |

New appointments are inserted with status `SCHEDULED`.

Application status rules in `AppointmentService`:

- only a `SCHEDULED` appointment can change status
- a status change cannot set the appointment back to `SCHEDULED`
- cancellation is allowed only from `SCHEDULED`
- patients cannot change appointment status

### Time and overlap

`AppointmentRules` defines:

- duration of 30 minutes
- half-open interval `[start, start + 30 minutes)`
- overlap when two such intervals intersect
- back-to-back appointments are allowed, for example 09:00–09:30 and 09:30–10:00

`Appointment.appointmentTime` itself is not restricted to future values. Historical rows remain persistable so status and prescription updates can succeed after the visit date. `@Future` is declared on `AppointmentRequest.appointmentTime`, which is the booking request.

### Availability used when booking

`AppointmentService.assertDoctorAvailable`:

1. Loads `doctor_availability` rows for the doctor and the appointment date.
2. If any date-specific windows exist, the appointment time must fall in `[start_time, end_time)`.
3. If no date-specific window exists for that date, the appointment time must be one of the doctor's recurring `doctor_availability_times` values.

Search by availability date uses `doctor_availability.available_date` through `DoctorRepository.findActiveByAvailableDate` and `findActiveBySpecialityAndAvailableDate`.

### Reporting procedures

`database/stored-procedures.sql` defines three reports over the same tables:

| Procedure | Design use |
| --- | --- |
| `GetDailyAppointmentReportByDoctor` | Joins `doctors`, `specialities`, and `appointments` for one date; counts all statuses separately |
| `GetDoctorWithMostPatientsByMonth` | Counts distinct non-cancelled patients per doctor for a month and year |
| `GetDoctorWithMostPatientsByYear` | Counts distinct non-cancelled patients per doctor for a year |

The monthly and yearly procedures exclude `CANCELLED` appointments. They include other statuses.

## 8. Entity-relationship diagram

```mermaid
erDiagram
    users ||--o| doctors : "user_id"
    users ||--o| patients : "user_id"
    specialities ||--o{ doctors : "speciality_id"
    doctors ||--o{ doctor_availability_times : "doctor_id"
    doctors ||--o{ doctor_availability : "doctor_id"
    patients ||--o{ patient_allergies : "patient_id"
    doctors ||--o{ appointments : "doctor_id"
    patients ||--o{ appointments : "patient_id"
    appointments ||--o{ prescriptions : "appointment_id"
    doctors ||--o{ prescriptions : "doctor_id"
    patients ||--o{ prescriptions : "patient_id"

    users {
        BIGINT id PK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role
        TINYINT enabled
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    specialities {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR description
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    doctors {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR name
        VARCHAR email UK
        VARCHAR phone
        BIGINT speciality_id FK
        TINYINT active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    doctor_availability_times {
        BIGINT doctor_id PK_FK
        TIME available_time PK
    }

    doctor_availability {
        BIGINT id PK
        BIGINT doctor_id FK
        DATE available_date
        TIME start_time
        TIME end_time
        INT slot_duration_minutes
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    patients {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR name
        VARCHAR email UK
        VARCHAR phone UK
        DATE date_of_birth
        VARCHAR gender
        VARCHAR address
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    patient_allergies {
        BIGINT patient_id PK_FK
        VARCHAR allergy PK
    }

    appointments {
        BIGINT id PK
        BIGINT doctor_id FK
        BIGINT patient_id FK
        DATETIME appointment_time
        VARCHAR status
        VARCHAR reason
        TIMESTAMP created_at
        TIMESTAMP updated_at
        VARCHAR active_slot_key UK
    }

    prescriptions {
        BIGINT id PK
        BIGINT appointment_id FK
        BIGINT doctor_id FK
        BIGINT patient_id FK
        VARCHAR medication
        VARCHAR dosage
        VARCHAR instructions
        TIMESTAMP created_at
    }
```

## 9. Source files

| Source | Use in this document |
| --- | --- |
| `database/schema.sql` | Tables, columns, types, keys, checks, indexes, generated column |
| `src/main/java/com/smartclinic/entity/*.java` | JPA table and relationship mapping |
| `src/main/java/com/smartclinic/repository/*.java` | Query relationships used by the application |
| `database/stored-procedures.sql` | Reporting joins and cancelled-appointment treatment |
| `src/main/java/com/smartclinic/util/AppointmentRules.java` | 30-minute half-open scheduling interval |
| `src/main/java/com/smartclinic/service/AppointmentService.java` | Booking availability, overlap, and status transitions |
| `src/main/java/com/smartclinic/service/PrescriptionService.java` | Prescription-to-appointment consistency rule |
