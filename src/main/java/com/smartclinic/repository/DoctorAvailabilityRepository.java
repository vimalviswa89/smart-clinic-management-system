package com.smartclinic.repository;

import com.smartclinic.entity.DoctorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, Long> {

    List<DoctorAvailability> findByDoctorIdAndAvailableDate(Long doctorId, LocalDate availableDate);

    List<DoctorAvailability> findByAvailableDate(LocalDate availableDate);
}
