package com.example.opd.consultation;

import java.time.LocalDateTime;

public record ConsultationResponse(
        Long id,
        Long appointmentId,
        Long patientId,
        String patientName,
        String doctor,
        LocalDateTime appointmentDateTime,
        String bloodPressure,
        Double temperatureC,
        String notes
) {
    public static ConsultationResponse from(Consultation consultation) {
        var appointment = consultation.getAppointment();
        return new ConsultationResponse(
                consultation.getId(),
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getName(),
                appointment.getDoctor(),
                appointment.getAppointmentDateTime(),
                consultation.getBloodPressure(),
                consultation.getTemperatureC(),
                consultation.getNotes());
    }
}
