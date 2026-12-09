package com.example.opd.consultation;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    List<Consultation> findByAppointmentPatientIdOrderByAppointmentAppointmentDateTimeDesc(Long patientId);
    boolean existsByAppointmentId(Long appointmentId);
}
