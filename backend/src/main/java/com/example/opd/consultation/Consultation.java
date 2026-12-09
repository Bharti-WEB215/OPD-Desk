package com.example.opd.consultation;

import com.example.opd.appointment.Appointment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "consultations")
public class Consultation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @Column(nullable = false, length = 30)
    private String bloodPressure;

    @Column(nullable = false)
    private Double temperatureC;

    @Column(length = 1000)
    private String notes;

    protected Consultation() {
    }

    public Consultation(Appointment appointment, String bloodPressure, Double temperatureC, String notes) {
        this.appointment = appointment;
        this.bloodPressure = bloodPressure.trim();
        this.temperatureC = temperatureC;
        this.notes = notes == null ? "" : notes.trim();
    }

    public Long getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public String getBloodPressure() { return bloodPressure; }
    public Double getTemperatureC() { return temperatureC; }
    public String getNotes() { return notes; }
}
