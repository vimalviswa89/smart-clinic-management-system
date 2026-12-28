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
}
