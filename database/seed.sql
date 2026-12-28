-- Sample data for local development and assignment evidence.
-- Passwords are BCrypt hashes of the local demo password Password123!
-- Do not use these accounts outside a local/dev database.
-- patients table contains exactly five rows.

USE smart_clinic;

SET @pwd = '$2a$10$yCVoEDxRZAwZdXr3D9Hlj./l2HgREEUNNHGDVsaLAifD4kAR.hJbu';
SET @now = '2026-12-01 09:00:00.000000';

INSERT INTO users (id, email, password_hash, role, enabled, created_at, updated_at) VALUES
(1, 'admin@smartclinic.local', @pwd, 'ADMIN', 1, @now, @now),
(2, 'ananya.rao@smartclinic.local', @pwd, 'DOCTOR', 1, @now, @now),
(3, 'rahul.mehta@smartclinic.local', @pwd, 'DOCTOR', 1, @now, @now),
(4, 'priya.nair@smartclinic.local', @pwd, 'DOCTOR', 1, @now, @now),
(5, 'meera.kapoor@smartclinic.local', @pwd, 'PATIENT', 1, @now, @now),
(6, 'arjun.singh@smartclinic.local', @pwd, 'PATIENT', 1, @now, @now),
(7, 'fatima.khan@smartclinic.local', @pwd, 'PATIENT', 1, @now, @now),
(8, 'joseph.thomas@smartclinic.local', @pwd, 'PATIENT', 1, @now, @now),
(9, 'leela.desai@smartclinic.local', @pwd, 'PATIENT', 1, @now, @now);

INSERT INTO specialities (id, name, description, created_at, updated_at) VALUES
(1, 'Cardiology', 'Heart and vascular care', @now, @now),
(2, 'Dermatology', 'Skin, hair, and nail care', @now, @now),
(3, 'Pediatrics', 'Care for infants, children, and adolescents', @now, @now),
(4, 'General Medicine', 'Primary care and routine consultations', @now, @now);

INSERT INTO doctors (id, user_id, name, email, phone, speciality_id, active, created_at, updated_at) VALUES
(1, 2, 'Dr. Ananya Rao', 'ananya.rao@smartclinic.local', '9876500001', 1, 1, @now, @now),
(2, 3, 'Dr. Rahul Mehta', 'rahul.mehta@smartclinic.local', '9876500002', 2, 1, @now, @now),
(3, 4, 'Dr. Priya Nair', 'priya.nair@smartclinic.local', '9876500003', 3, 1, @now, @now);

INSERT INTO doctor_availability_times (doctor_id, available_time) VALUES
(1, '09:00:00'), (1, '09:30:00'), (1, '10:00:00'), (1, '10:30:00'),
(2, '11:00:00'), (2, '11:30:00'), (2, '14:00:00'),
(3, '09:00:00'), (3, '09:30:00'), (3, '15:00:00');

INSERT INTO doctor_availability (id, doctor_id, available_date, start_time, end_time, slot_duration_minutes, created_at, updated_at) VALUES
(1, 1, '2026-06-15', '09:00:00', '12:00:00', 30, @now, @now),
(2, 2, '2026-06-15', '11:00:00', '15:00:00', 30, @now, @now),
(3, 3, '2026-06-16', '09:00:00', '13:00:00', 30, @now, @now),
(4, 1, '2027-01-12', '09:00:00', '12:00:00', 30, @now, @now),
(5, 2, '2027-01-12', '11:00:00', '15:00:00', 30, @now, @now);

INSERT INTO patients (id, user_id, name, email, phone, date_of_birth, gender, address, created_at, updated_at) VALUES
(1, 5, 'Meera Kapoor', 'meera.kapoor@smartclinic.local', '9123400001', '1992-04-18', 'Female', '12 Lake View Road, Pune', @now, @now),
(2, 6, 'Arjun Singh', 'arjun.singh@smartclinic.local', '9123400002', '1988-11-02', 'Male', '44 MG Road, Bengaluru', @now, @now),
(3, 7, 'Fatima Khan', 'fatima.khan@smartclinic.local', '9123400003', '1995-07-29', 'Female', '8 Park Street, Hyderabad', @now, @now),
(4, 8, 'Joseph Thomas', 'joseph.thomas@smartclinic.local', '9123400004', '1979-01-11', 'Male', '21 Church Lane, Kochi', @now, @now),
(5, 9, 'Leela Desai', 'leela.desai@smartclinic.local', '9123400005', '2001-09-05', 'Female', '3 Riverfront Avenue, Ahmedabad', @now, @now);

INSERT INTO patient_allergies (patient_id, allergy) VALUES
(1, 'Penicillin'),
(3, 'Peanuts'),
(5, 'Dust');

INSERT INTO appointments (id, doctor_id, patient_id, appointment_time, status, reason, created_at, updated_at) VALUES
(1, 1, 1, '2026-06-15 09:00:00.000000', 'COMPLETED', 'Chest pain follow-up', @now, @now),
(2, 1, 2, '2026-06-15 09:30:00.000000', 'COMPLETED', 'Blood pressure review', @now, @now),
(3, 1, 3, '2026-06-15 10:00:00.000000', 'CANCELLED', 'Routine cardiac check', @now, @now),
(4, 2, 3, '2026-06-15 11:00:00.000000', 'COMPLETED', 'Skin rash', @now, @now),
(5, 2, 4, '2026-06-15 11:30:00.000000', 'COMPLETED', 'Acne consultation', @now, @now),
(6, 3, 5, '2026-06-16 09:00:00.000000', 'COMPLETED', 'Child wellness visit', @now, @now),
(7, 1, 1, '2026-07-10 09:00:00.000000', 'COMPLETED', 'Medication review', @now, @now),
(8, 1, 4, '2027-01-12 09:00:00.000000', 'SCHEDULED', 'Annual cardiac review', @now, @now),
(9, 2, 5, '2027-01-12 11:00:00.000000', 'SCHEDULED', 'Follow-up dermatology visit', @now, @now);

INSERT INTO prescriptions (id, appointment_id, doctor_id, patient_id, medication, dosage, instructions, created_at) VALUES
(1, 1, 1, 1, 'Atorvastatin', '10 mg once daily', 'Take at night after food.', @now),
(2, 2, 1, 2, 'Amlodipine', '5 mg once daily', 'Take in the morning with water.', @now),
(3, 4, 2, 3, 'Cetirizine', '10 mg once daily', 'Take at bedtime for five days.', @now),
(4, 6, 3, 5, 'Vitamin D3', '1000 IU once daily', 'Take with breakfast.', @now);
