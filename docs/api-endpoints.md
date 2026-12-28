# API Endpoint Reference

Base URL for local runs: `http://localhost:8080`

Send `Authorization: Bearer <token>` on every endpoint except registration, login, and the placeholder home page.

Error responses use this JSON shape:

```json
{
  "timestamp": "2026-07-01T09:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "email": "must be a well-formed email address"
  }
}
```

`fieldErrors` is present only for request-body validation failures.

## Authentication

| Method | Path | Auth | Success |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public | 201 |
| POST | `/api/auth/login` | Public | 200 |
| GET | `/api/auth/me` | Authenticated | 200 |

Register body:

```json
{
  "name": "Fatima Khan",
  "email": "fatima.khan@smartclinic.local",
  "password": "Password123!",
  "phone": "9123400003",
  "dateOfBirth": "1994-03-12",
  "gender": "Female",
  "address": "12 Clinic Road"
}
```

Self-registration always creates a `PATIENT`. Supplying `ADMIN` or `DOCTOR` is rejected with 400. Duplicate email or phone returns 409.

Login body:

```json
{
  "email": "fatima.khan@smartclinic.local",
  "password": "Password123!"
}
```

`GET /api/auth/me` returns `userId`, `email`, `role`, `name`, and `profileId`.

Successful auth response:

```json
{
  "token": "<jwt>",
  "tokenType": "Bearer",
  "userId": 10,
  "email": "fatima.khan@smartclinic.local",
  "role": "PATIENT"
}
```

Invalid credentials return 401. Password hashes are never returned.

## Doctors

| Method | Path | Auth | Success |
| --- | --- | --- | --- |
| GET | `/api/doctors` | Any authenticated user | 200 |
| GET | `/api/doctors/{id}` | Any authenticated user | 200 |
| GET | `/api/doctors/speciality/{specialityId}` | Any authenticated user | 200 |
| GET | `/api/doctors/{id}/availability?date=YYYY-MM-DD` | Any authenticated user | 200 |
| POST | `/api/doctors` | `ADMIN` | 201 |
| PUT | `/api/doctors/{id}` | `ADMIN` | 200 |

Optional list filters: `name`, `speciality`, `availableDate`. Admins listing doctors without filters receive active and inactive records.

`GET /api/specialities` returns `{ id, name, description }` for doctor forms and patient search.

Admin create/update body:

```json
{
  "name": "Dr. Ananya Rao",
  "email": "ananya.rao@smartclinic.local",
  "password": "Password123!",
  "phone": "9876500001",
  "specialityId": 1,
  "availabilityTimes": ["09:00:00", "09:30:00"],
  "active": true
}
```

`password` is required on create and optional on update. The same admin operations are also available at `/api/admin/doctors`.

## Patients

| Method | Path | Auth | Success |
| --- | --- | --- | --- |
| GET | `/api/patients` | `ADMIN` | 200 |
| GET | `/api/patients/{id}` | Owner, doctor, or admin | 200 |
| PUT | `/api/patients/{id}` | Owner or admin | 200 |

A patient who requests another patient's id receives 403.

Update body:

```json
{
  "name": "Meera Kapoor",
  "phone": "9123400001",
  "dateOfBirth": "1990-01-01",
  "gender": "Female",
  "address": "22 Lake View",
  "allergies": ["Penicillin"]
}
```

## Appointments

| Method | Path | Auth | Success |
| --- | --- | --- | --- |
| POST | `/api/appointments` | `PATIENT` or `ADMIN` | 201 |
| GET | `/api/appointments` | Authenticated; scoped to the caller | 200 |
| GET | `/api/appointments/{id}` | Owner patient, assigned doctor, or admin | 200 |
| GET | `/api/appointments/patient/{patientId}` | That patient or admin | 200 |
| GET | `/api/appointments/doctor/{doctorId}` | That doctor or admin | 200 |
| PUT | `/api/appointments/{id}/status` | Assigned doctor or admin | 200 |
| PUT | `/api/appointments/{id}/cancel` | Owner patient, assigned doctor, or admin | 200 |

Booking body:

```json
{
  "doctorId": 1,
  "appointmentTime": "2026-07-01T09:00:00",
  "reason": "Follow-up consultation"
}
```

Admins must also send `patientId`. Patients may omit it; if they send another patient's id, the request is rejected with 403.

Booking rules:

- `appointmentTime` must be in the future.
- The doctor and patient must exist, and the doctor must be active.
- The start time must match a recurring availability time, or fall inside a date-specific availability window.
- Active appointments occupy `[start, start + 30 minutes)`.
- Overlapping active bookings return 409.
- Back-to-back bookings such as 09:00 and 09:30 are allowed.
- Cancelled appointments do not occupy the slot.

Status update body:

```json
{
  "status": "COMPLETED"
}
```

Only `SCHEDULED` appointments can change status or be cancelled. Patients cannot change status. Invalid transitions return 400.

## Prescriptions

| Method | Path | Auth | Success |
| --- | --- | --- | --- |
| POST | `/api/prescriptions` | Assigned doctor or admin | 201 |
| GET | `/api/prescriptions` | Authenticated; scoped to the caller | 200 |
| GET | `/api/prescriptions/{id}` | Linked patient, assigned doctor, or admin | 200 |
| GET | `/api/prescriptions/appointment/{appointmentId}` | Linked patient, assigned doctor, or admin | 200 |

Create body:

```json
{
  "appointmentId": 1,
  "medication": "Atorvastatin",
  "dosage": "10 mg",
  "instructions": "Take at night"
}
```

Optional `doctorId` and `patientId` must match the linked appointment. A mismatch returns 400. Unauthorized access returns 403.

## Status codes

| Code | Meaning |
| --- | --- |
| 200 | Successful retrieval or update |
| 201 | Successful creation |
| 400 | Invalid request or validation failure |
| 401 | Missing or invalid authentication |
| 403 | Authenticated but not allowed |
| 404 | Resource not found |
| 409 | Duplicate email/phone or appointment conflict |
