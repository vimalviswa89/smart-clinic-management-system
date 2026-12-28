package com.smartclinic.controller;

import com.smartclinic.dto.SpecialityResponse;
import com.smartclinic.repository.SpecialityRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/specialities")
public class SpecialityController {

    private final SpecialityRepository specialityRepository;

    public SpecialityController(SpecialityRepository specialityRepository) {
        this.specialityRepository = specialityRepository;
    }

    @GetMapping
    public ResponseEntity<List<SpecialityResponse>> list() {
        return ResponseEntity.ok(
                specialityRepository.findAll().stream()
                        .map(speciality -> new SpecialityResponse(
                                speciality.getId(),
                                speciality.getName(),
                                speciality.getDescription()
                        ))
                        .toList()
        );
    }
}
