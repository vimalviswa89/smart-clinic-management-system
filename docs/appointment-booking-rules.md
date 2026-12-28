# Appointment Booking Rules

These rules are Phase 3 design constraints for later booking services. MySQL and MongoDB have not been executed in this environment.

## Future-date validation

`Appointment.appointmentTime` is required (`@NotNull`) and may be historical. `@Future` belongs on the Phase 4 booking request DTO so doctors can update status or prescriptions for past visits.

## Duration and overlap

- Default duration is 30 minutes, matching `doctor_availability.slot_duration_minutes`.
- Each appointment occupies the half-open interval `[start, start + 30 minutes)`.
- Two appointments overlap when those intervals intersect.
- Back-to-back appointments are allowed: 09:00–09:30 and 09:30–10:00 do not overlap.
- Cancelled appointments do not block a slot.

`AppointmentRules` and `AppointmentRepository.findActiveOverlapping` implement the query window. A repository existence check alone does **not** prevent two concurrent requests from both seeing a free slot.

## Cancelled slot reuse

MySQL 8 schema uses a stored generated column:

- `active_slot_key` is `NULL` when `status = 'CANCELLED'`
- otherwise it is `doctor_id + appointment_time`
- `UNIQUE (active_slot_key)` allows multiple `NULL`s, so cancelled rows can share a timestamp
- two non-cancelled rows for the same doctor and time cannot share a key

Hibernate does not map `active_slot_key`. Extra database columns are acceptable with `ddl-auto=validate`. The JPA unique constraint on `(doctor_id, appointment_time)` was removed because it blocked cancelled-slot reuse.

H2 `@DataJpaTest` uses Hibernate `create-drop` and does **not** create `active_slot_key`. H2 tests can show repository behaviour after cancellation, but they do **not** verify the MySQL generated unique key.

## Concurrent booking

Phase 4 `AppointmentService` should:

1. Run booking in a transaction.
2. Recheck overlap inside that transaction.
3. Insert the appointment.
4. Treat a MySQL duplicate-key error on `uk_active_doctor_appointment_slot` as a conflict.

Optional later hardening: `SELECT ... FOR UPDATE` on the doctor row. That lock has not been added or tested here.

## Prescription consistency

Phase 4 must reject a prescription whose doctor or patient does not match the linked appointment. No extra cascades were added in Phase 3.
