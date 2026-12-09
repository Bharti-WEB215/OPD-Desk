package com.example.opd.patient;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientRepository patients;

    public PatientController(PatientRepository patients) {
        this.patients = patients;
    }

    @GetMapping
    public List<Patient> list(@RequestParam(defaultValue = "") String search) {
        if (search.isBlank()) {
            return patients.findAllByOrderByNameAsc();
        }
        return patients.findByNameContainingIgnoreCaseOrPhoneContainingOrderByNameAsc(search, search);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Patient create(@Valid @RequestBody PatientRequest request) {
        return patients.save(new Patient(request.name(), request.gender(), request.age(), request.phone()));
    }
}
