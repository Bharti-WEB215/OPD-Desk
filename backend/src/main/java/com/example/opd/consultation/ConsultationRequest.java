package com.example.opd.consultation;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConsultationRequest(
        @NotBlank @Size(max = 30) String bloodPressure,
        @NotNull @DecimalMin("25.0") @DecimalMax("45.0") Double temperatureC,
        @Size(max = 1000) String notes
) {
}
