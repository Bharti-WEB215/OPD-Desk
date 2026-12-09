package com.example.opd.appointment;

import com.example.opd.patient.Patient;
import com.example.opd.patient.PatientRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final PatientRepository patients;

    public AppointmentService(AppointmentRepository appointments, PatientRepository patients) {
        this.appointments = appointments;
        this.patients = patients;
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForDate(LocalDate date) {
        return appointments
                .findByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanOrderByAppointmentDateTimeAsc(
                        date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @Transactional
    public AppointmentResponse book(AppointmentRequest request) {
        Patient patient = patients.findById(request.patientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
        return AppointmentResponse.from(appointments.save(
                new Appointment(patient, request.doctor(), request.appointmentDateTime())));
    }
}
