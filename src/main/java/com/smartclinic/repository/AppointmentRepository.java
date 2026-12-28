package com.smartclinic.repository;

import com.smartclinic.entity.Appointment;
import com.smartclinic.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctorIdOrderByAppointmentTimeAsc(Long doctorId);

    List<Appointment> findByPatientIdOrderByAppointmentTimeAsc(Long patientId);

    @Query("""
            select a from Appointment a
            where a.doctor.id = :doctorId
              and a.appointmentTime >= :start
              and a.appointmentTime < :end
            order by a.appointmentTime
            """)
    List<Appointment> findByDoctorIdAndAppointmentDate(
            @Param("doctorId") Long doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    boolean existsByDoctorIdAndAppointmentTimeAndStatusNot(
            Long doctorId,
            LocalDateTime appointmentTime,
            AppointmentStatus status
    );

    @Query("""
            select case when count(a) > 0 then true else false end
            from Appointment a
            where a.doctor.id = :doctorId
              and a.appointmentTime = :appointmentTime
              and a.status <> com.smartclinic.entity.AppointmentStatus.CANCELLED
            """)
    boolean existsActiveConflict(
            @Param("doctorId") Long doctorId,
            @Param("appointmentTime") LocalDateTime appointmentTime
    );

    /**
     * Finds active appointments whose 30-minute half-open intervals can overlap
     * a new start. Callers should pass {@code AppointmentRules.overlapWindowStart/End}.
     * This query does not prevent concurrent inserts; Phase 4 must combine it
     * with a transaction and the MySQL active-slot unique key.
     */
    @Query("""
            select a from Appointment a
            where a.doctor.id = :doctorId
              and a.status <> com.smartclinic.entity.AppointmentStatus.CANCELLED
              and a.appointmentTime > :windowStart
              and a.appointmentTime < :windowEnd
            order by a.appointmentTime
            """)
    List<Appointment> findActiveOverlapping(
            @Param("doctorId") Long doctorId,
            @Param("windowStart") LocalDateTime windowStart,
            @Param("windowEnd") LocalDateTime windowEnd
    );
}
