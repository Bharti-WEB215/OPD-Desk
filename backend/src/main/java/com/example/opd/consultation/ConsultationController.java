package com.example.opd.consultation;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ConsultationController {
    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping("/appointments/{appointmentId}/consultation")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultationResponse complete(
            @PathVariable long appointmentId, @Valid @RequestBody ConsultationRequest request) {
        return consultationService.complete(appointmentId, request);
    }

    @GetMapping("/patients/{patientId}/consultations")
    public List<ConsultationResponse> listForPatient(@PathVariable long patientId) {
        return consultationService.listForPatient(patientId);
    }
}
