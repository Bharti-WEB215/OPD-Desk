package com.example.opd.demo;

import com.example.opd.appointment.Appointment;
import com.example.opd.appointment.AppointmentRepository;
import com.example.opd.patient.Patient;
import com.example.opd.patient.PatientRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class DemoDataBootstrap implements ApplicationRunner {
    private final PatientRepository patients;
    private final AppointmentRepository appointments;

    public DemoDataBootstrap(PatientRepository patients, AppointmentRepository appointments) {
        this.patients = patients;
        this.appointments = appointments;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (patients.count() > 0) {
            return;
        }

        List<Patient> demoPatients = patients.saveAll(List.of(
                new Patient("Aarav Sharma", "Male", 34, "+91 90000 00001"),
                new Patient("Meera Iyer", "Female", 28, "+91 90000 00002"),
                new Patient("Kabir Patel", "Male", 52, "+91 90000 00003")));

        LocalDate today = LocalDate.now();
        appointments.saveAll(List.of(
                new Appointment(demoPatients.get(0), "Dr. Neha Kapoor", today.atTime(10, 30)),
                new Appointment(demoPatients.get(1), "Dr. Vikram Rao", today.atTime(13, 0)),
                new Appointment(demoPatients.get(2), "Dr. Asha Menon", today.atTime(15, 30))));
    }
}
