package com.example.opd.consultation;

import com.example.opd.appointment.Appointment;
import com.example.opd.appointment.AppointmentRepository;
import com.example.opd.appointment.AppointmentStatus;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConsultationService {
    private final ConsultationRepository consultations;
    private final AppointmentRepository appointments;

    public ConsultationService(ConsultationRepository consultations, AppointmentRepository appointments) {
        this.consultations = consultations;
        this.appointments = appointments;
    }

    @Transactional
    public ConsultationResponse complete(Long appointmentId, ConsultationRequest request) {
        Appointment appointment = appointments.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || consultations.existsByAppointmentId(appointmentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This appointment is already completed");
        }
        Consultation consultation = consultations.save(new Consultation(
                appointment, request.bloodPressure(), request.temperatureC(), request.notes()));
        appointment.complete();
        return ConsultationResponse.from(consultation);
    }

    @Transactional(readOnly = true)
    public List<ConsultationResponse> listForPatient(Long patientId) {
        return consultations.findByAppointmentPatientIdOrderByAppointmentAppointmentDateTimeDesc(patientId)
                .stream()
                .map(ConsultationResponse::from)
                .toList();
    }
}
