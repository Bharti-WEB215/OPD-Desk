package com.example.opd.patient;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PatientRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Pattern(regexp = "(?i)^(male|female|other)$", message = "Gender must be Male, Female, or Other") String gender,
        @NotNull @Min(0) @Max(130) Integer age,
        @NotBlank @Size(max = 20) @Pattern(regexp = "^[+0-9() .-]{7,20}$", message = "Enter a valid phone number") String phone
) {
}
