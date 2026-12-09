package com.example.opd.appointment;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record AppointmentRequest(
        @NotNull @Positive Long patientId,
        @NotBlank @Size(max = 100) String doctor,
        @NotNull @FutureOrPresent LocalDateTime appointmentDateTime
) {
}
