-- Smart Clinic Management System
-- MySQL 8.x schema. Apply before starting the application with ddl-auto=validate.

CREATE DATABASE IF NOT EXISTS smart_clinic
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_clinic;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(120) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'DOCTOR', 'PATIENT'))
) ENGINE=InnoDB;

CREATE TABLE specialities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    description VARCHAR(255) NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_specialities_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE doctors (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    speciality_id BIGINT NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_doctors_user UNIQUE (user_id),
    CONSTRAINT uk_doctors_email UNIQUE (email),
    CONSTRAINT fk_doctors_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_doctors_speciality FOREIGN KEY (speciality_id) REFERENCES specialities (id)
) ENGINE=InnoDB;

CREATE TABLE doctor_availability_times (
    doctor_id BIGINT NOT NULL,
    available_time TIME NOT NULL,
    PRIMARY KEY (doctor_id, available_time),
    CONSTRAINT fk_doctor_availability_times_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE doctor_availability (
    id BIGINT NOT NULL AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    available_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    slot_duration_minutes INT NOT NULL DEFAULT 30,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_doctor_availability_slot UNIQUE (doctor_id, available_date, start_time),
    CONSTRAINT fk_doctor_availability_doctor FOREIGN KEY (doctor_id) REFERENCES doctors (id),
    CONSTRAINT chk_doctor_availability_window CHECK (end_time > start_time),
    CONSTRAINT chk_doctor_availability_slot CHECK (slot_duration_minutes BETWEEN 10 AND 120)
) ENGINE=InnoDB;

CREATE TABLE patients (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    date_of_birth DATE NULL,
    gender VARCHAR(20) NULL,
    address VARCHAR(255) NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_patients_user UNIQUE (user_id),
    CONSTRAINT uk_patients_email UNIQUE (email),
    CONSTRAINT uk_patients_phone UNIQUE (phone),
    CONSTRAINT fk_patients_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE patient_allergies (
    patient_id BIGINT NOT NULL,
    allergy VARCHAR(80) NOT NULL,
    PRIMARY KEY (patient_id, allergy),
    CONSTRAINT fk_patient_allergies_patient
        FOREIGN KEY (patient_id) REFERENCES patients (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE appointments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    appointment_time DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL,
    reason VARCHAR(255) NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    -- NULL when cancelled so the slot can be reused. Unique among active rows.
    -- Hibernate does not map this column; ddl-auto=validate ignores extra DB columns.
    active_slot_key VARCHAR(80)
        GENERATED ALWAYS AS (
            CASE
                WHEN status = 'CANCELLED' THEN NULL
                ELSE CONCAT(doctor_id, '#', DATE_FORMAT(appointment_time, '%Y-%m-%d %H:%i:%s.%f'))
            END
        ) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uk_active_doctor_appointment_slot UNIQUE (active_slot_key),
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id) REFERENCES doctors (id),
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id) REFERENCES patients (id),
    CONSTRAINT chk_appointments_status CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED', 'NO_SHOW'))
) ENGINE=InnoDB;

CREATE TABLE prescriptions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    appointment_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    medication VARCHAR(120) NOT NULL,
    dosage VARCHAR(80) NOT NULL,
    instructions VARCHAR(500) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_prescriptions_appointment FOREIGN KEY (appointment_id) REFERENCES appointments (id),
    CONSTRAINT fk_prescriptions_doctor FOREIGN KEY (doctor_id) REFERENCES doctors (id),
    CONSTRAINT fk_prescriptions_patient FOREIGN KEY (patient_id) REFERENCES patients (id)
) ENGINE=InnoDB;

CREATE INDEX idx_doctors_speciality ON doctors (speciality_id);
CREATE INDEX idx_doctors_name ON doctors (name);
CREATE INDEX idx_doctors_active ON doctors (active);
CREATE INDEX idx_patients_name ON patients (name);
CREATE INDEX idx_appointments_patient ON appointments (patient_id);
CREATE INDEX idx_appointments_time ON appointments (appointment_time);
CREATE INDEX idx_appointments_status ON appointments (status);
CREATE INDEX idx_doctor_availability_date ON doctor_availability (available_date);
CREATE INDEX idx_prescriptions_patient ON prescriptions (patient_id);
CREATE INDEX idx_prescriptions_doctor ON prescriptions (doctor_id);
