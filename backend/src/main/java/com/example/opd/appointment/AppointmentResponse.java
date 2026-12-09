package com.example.opd.appointment;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long patientId,
        String patientName,
        String patientPhone,
        String doctor,
        LocalDateTime appointmentDateTime,
        AppointmentStatus status
) {
    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getName(),
                appointment.getPatient().getPhone(),
                appointment.getDoctor(),
                appointment.getAppointmentDateTime(),
                appointment.getStatus());
    }
}
