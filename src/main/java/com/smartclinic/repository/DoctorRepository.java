package com.smartclinic.repository;

import com.smartclinic.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByEmail(String email);

    Optional<Doctor> findByUser_Id(Long userId);

    List<Doctor> findByActiveTrue();

    List<Doctor> findByNameContainingIgnoreCase(String name);

    List<Doctor> findBySpeciality_NameIgnoreCase(String specialityName);

    List<Doctor> findBySpeciality_NameIgnoreCaseAndActiveTrue(String specialityName);

    @Query("""
            select distinct d from Doctor d
            join DoctorAvailability da on da.doctor = d
            where d.active = true
              and da.availableDate = :availableDate
            """)
    List<Doctor> findActiveByAvailableDate(@Param("availableDate") LocalDate availableDate);

    @Query("""
            select distinct d from Doctor d
            join DoctorAvailability da on da.doctor = d
            where d.active = true
              and lower(d.speciality.name) = lower(:specialityName)
              and da.availableDate = :availableDate
            """)
    List<Doctor> findActiveBySpecialityAndAvailableDate(
            @Param("specialityName") String specialityName,
            @Param("availableDate") LocalDate availableDate
    );
}
