-- Coursera evidence queries for Smart Clinic Management System.
-- Run after schema.sql, seed.sql, and stored-procedures.sql.
-- Dates and ids below come from database/seed.sql.
-- This file does not contain expected output. Capture the real MySQL results.

USE smart_clinic;

-- 1. List tables
SHOW TABLES;

-- 2. Show patient records. seed.sql inserts exactly five patients.
SELECT id, name, email, phone, date_of_birth, gender
FROM patients
ORDER BY id;

SELECT COUNT(*) AS patient_count
FROM patients;

-- 3. Daily appointment report for a date that exists in seed.sql
CALL GetDailyAppointmentReportByDoctor('2026-06-15');

-- 4. Doctor with the most distinct patients in a seeded month
CALL GetDoctorWithMostPatientsByMonth(6, 2026);

-- 5. Doctor with the most distinct patients in a seeded year
CALL GetDoctorWithMostPatientsByYear(2026);
