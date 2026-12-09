package com.example.opd.patient;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findAllByOrderByNameAsc();
    List<Patient> findByNameContainingIgnoreCaseOrPhoneContainingOrderByNameAsc(String name, String phone);
}
