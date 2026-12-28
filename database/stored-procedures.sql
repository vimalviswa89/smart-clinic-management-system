-- Stored procedures for clinic reports.
-- Apply after schema.sql. Table and column names match the JPA/MySQL schema.

USE smart_clinic;

DROP PROCEDURE IF EXISTS GetDailyAppointmentReportByDoctor;
DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByMonth;
DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByYear;

DELIMITER $$

CREATE PROCEDURE GetDailyAppointmentReportByDoctor(IN p_report_date DATE)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        s.name AS speciality,
        COUNT(a.id) AS appointment_count,
        SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_count,
        SUM(CASE WHEN a.status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_count,
        SUM(CASE WHEN a.status = 'SCHEDULED' THEN 1 ELSE 0 END) AS scheduled_count
    FROM doctors d
    INNER JOIN specialities s ON s.id = d.speciality_id
    LEFT JOIN appointments a
        ON a.doctor_id = d.id
       AND DATE(a.appointment_time) = p_report_date
    GROUP BY d.id, d.name, s.name
    ORDER BY appointment_count DESC, d.name ASC;
END $$

CREATE PROCEDURE GetDoctorWithMostPatientsByMonth(IN p_month INT, IN p_year INT)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        s.name AS speciality,
        COUNT(DISTINCT a.patient_id) AS distinct_patient_count
    FROM doctors d
    INNER JOIN specialities s ON s.id = d.speciality_id
    INNER JOIN appointments a ON a.doctor_id = d.id
    WHERE MONTH(a.appointment_time) = p_month
      AND YEAR(a.appointment_time) = p_year
      AND a.status <> 'CANCELLED'
    GROUP BY d.id, d.name, s.name
    ORDER BY distinct_patient_count DESC, d.name ASC
    LIMIT 1;
END $$

CREATE PROCEDURE GetDoctorWithMostPatientsByYear(IN p_year INT)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        s.name AS speciality,
        COUNT(DISTINCT a.patient_id) AS distinct_patient_count
    FROM doctors d
    INNER JOIN specialities s ON s.id = d.speciality_id
    INNER JOIN appointments a ON a.doctor_id = d.id
    WHERE YEAR(a.appointment_time) = p_year
      AND a.status <> 'CANCELLED'
    GROUP BY d.id, d.name, s.name
    ORDER BY distinct_patient_count DESC, d.name ASC
    LIMIT 1;
END $$

DELIMITER ;

-- Example calls:
-- CALL GetDailyAppointmentReportByDoctor('2026-06-15');
-- CALL GetDoctorWithMostPatientsByMonth(6, 2026);
-- CALL GetDoctorWithMostPatientsByYear(2026);
