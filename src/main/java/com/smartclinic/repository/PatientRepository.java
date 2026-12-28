package com.smartclinic.repository;

import com.smartclinic.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByEmail(String email);

    Optional<Patient> findByUser_Id(Long userId);

    Optional<Patient> findByPhone(String phone);

    /**
     * Looks up a patient when either the email or the phone number matches.
     */
    Optional<Patient> findByEmailOrPhone(String email, String phone);

    boolean existsByEmail(String email);
}
