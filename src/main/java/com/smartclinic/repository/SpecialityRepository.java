package com.smartclinic.repository;

import com.smartclinic.entity.Speciality;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpecialityRepository extends JpaRepository<Speciality, Long> {

    Optional<Speciality> findByNameIgnoreCase(String name);
}
