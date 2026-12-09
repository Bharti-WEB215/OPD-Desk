import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  Appointment,
  AuthUser,
  Consultation,
  OpdApiService,
  Patient,
} from './opd-api.service';

type Screen = 'patients' | 'appointments' | 'consultations';

@Component({
  selector: 'opd-root',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent implements OnInit {
  private readonly api = inject(OpdApiService);

  screen: Screen = 'patients';
  isDemoMode = false;
  isAuthenticated = false;
  isCheckingSession = true;
  currentUser: AuthUser | null = null;
  patients: Patient[] = [];
  appointments: Appointment[] = [];
  consultations: Consultation[] = [];
  search = '';
  selectedAppointmentId: number | null = null;
  consultationPatientId: number | null = null;
  isSaving = false;
  errorMessage = '';
  notice = '';

  patientForm = { name: '', gender: '', age: null as number | null, phone: '' };
  appointmentForm = {
    patientId: null as number | null,
    doctor: '',
    appointmentDateTime: this.nextHour(),
  };
  consultationForm = { bloodPressure: '', temperatureC: null as number | null, notes: '' };
  loginForm = { username: '', password: '' };

  ngOnInit(): void {
    this.restoreSession();
  }

  get todayLabel(): string {
    return new Intl.DateTimeFormat('en', {
      weekday: 'long',
      month: 'long',
      day: 'numeric',
      year: 'numeric',
    }).format(new Date());
  }

  get bookedAppointments(): Appointment[] {
    return this.appointments.filter((appointment) => appointment.status === 'BOOKED');
  }

  private loadWorkspace(): void {
    this.loadPatients();
    this.loadAppointments();
  }

  restoreSession(): void {
    this.api.getAuthMode().subscribe({
      next: ({ demoMode }) => {
        this.isDemoMode = demoMode;
        this.api.getCsrfToken().subscribe({
          next: () => {
            if (this.isDemoMode) {
              this.currentUser = { username: 'Local demo', role: 'DEMO' };
              this.isAuthenticated = true;
              this.isCheckingSession = false;
              this.loadWorkspace();
              return;
            }

            this.api.getCurrentUser().subscribe({
              next: (user) => {
                this.currentUser = user;
                this.isAuthenticated = true;
                this.isCheckingSession = false;
                this.loadWorkspace();
              },
              error: (error: unknown) => {
                this.isCheckingSession = false;
                if (error instanceof HttpErrorResponse && error.status === 401) return;
                this.showError(error);
              },
            });
          },
          error: (error: unknown) => {
            this.isCheckingSession = false;
            this.showError(error);
          },
        });
      },
      error: (error: unknown) => {
        this.isCheckingSession = false;
        this.showError(error);
      },
    });
  }

  login(): void {
    this.isSaving = true;
    this.clearMessages();
    this.api.getCsrfToken().subscribe({
      next: () => this.api.login(
        this.loginForm.username,
        this.isDemoMode ? undefined : this.loginForm.password,
      ).subscribe({
        next: () => this.api.getCurrentUser().subscribe({
          next: (user) => {
            this.currentUser = user;
            this.isAuthenticated = true;
            this.loginForm.password = '';
            this.isSaving = false;
            this.loadWorkspace();
          },
          error: (error: unknown) => {
            this.showError(error);
            this.isSaving = false;
          },
        }),
        error: (error: unknown) => {
          this.showError(error);
          this.isSaving = false;
        },
      }),
      error: (error: unknown) => {
        this.showError(error);
        this.isSaving = false;
      },
    });
  }

  logout(): void {
    this.isSaving = true;
    this.api.logout().subscribe({
      next: () => {
        this.currentUser = null;
        this.isAuthenticated = false;
        this.isSaving = false;
        this.clearMessages();
      },
      error: (error: unknown) => {
        this.showError(error);
        this.isSaving = false;
      },
    });
  }

  loadPatients(): void {
    this.api.getPatients(this.search).subscribe({
      next: (patients) => {
        this.patients = patients;
        this.errorMessage = '';
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  loadAppointments(): void {
    this.api.getAppointments(this.todayDate()).subscribe({
      next: (appointments) => {
        this.appointments = appointments;
        this.errorMessage = '';
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  registerPatient(): void {
    if (this.patientForm.age === null) return;
    this.isSaving = true;
    this.clearMessages();
    this.api.createPatient({
      ...this.patientForm,
      age: this.patientForm.age,
    }).subscribe({
      next: (patient) => {
        this.search = '';
        this.loadPatients();
        this.patientForm = { name: '', gender: '', age: null, phone: '' };
        this.notice = `${patient.name} was registered.`;
        this.isSaving = false;
      },
      error: (error: unknown) => {
        this.showError(error);
        this.isSaving = false;
      },
    });
  }

  bookAppointment(): void {
    const { patientId, doctor, appointmentDateTime } = this.appointmentForm;
    if (patientId === null) return;
    this.isSaving = true;
    this.clearMessages();
    this.api.createAppointment({
      patientId,
      doctor,
      appointmentDateTime: appointmentDateTime.length === 16
        ? `${appointmentDateTime}:00`
        : appointmentDateTime,
    }).subscribe({
      next: (appointment) => {
        if (appointment.appointmentDateTime.startsWith(this.todayDate())) {
          this.appointments = [...this.appointments, appointment]
            .sort((a, b) => a.appointmentDateTime.localeCompare(b.appointmentDateTime));
        }
        this.appointmentForm = {
          patientId: null,
          doctor: '',
          appointmentDateTime: this.nextHour(),
        };
        this.notice = `Appointment booked for ${appointment.patientName}.`;
        this.isSaving = false;
      },
      error: (error: unknown) => {
        this.showError(error);
        this.isSaving = false;
      },
    });
  }

  completeConsultation(): void {
    if (this.selectedAppointmentId === null || this.consultationForm.temperatureC === null) return;
    this.isSaving = true;
    this.clearMessages();
    this.api.completeConsultation(this.selectedAppointmentId, {
      bloodPressure: this.consultationForm.bloodPressure,
      temperatureC: this.consultationForm.temperatureC,
      notes: this.consultationForm.notes,
    }).subscribe({
      next: (consultation) => {
        this.consultationForm = { bloodPressure: '', temperatureC: null, notes: '' };
        this.notice = `Consultation for ${consultation.patientName} marked complete.`;
        this.loadAppointments();
        if (this.consultationPatientId === consultation.patientId) {
          this.loadConsultations(consultation.patientId);
        }
        this.isSaving = false;
      },
      error: (error: unknown) => {
        this.showError(error);
        this.isSaving = false;
      },
    });
  }

  loadConsultations(patientId: number | null): void {
    this.consultationPatientId = patientId;
    this.consultations = [];
    if (patientId === null) return;
    this.api.getConsultations(patientId).subscribe({
      next: (consultations) => {
        this.consultations = consultations;
        this.errorMessage = '';
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  setScreen(screen: Screen): void {
    this.screen = screen;
    this.clearMessages();
    if (screen === 'appointments') this.loadAppointments();
  }

  formatDateTime(value: string): string {
    return new Intl.DateTimeFormat('en', {
      month: 'short',
      day: 'numeric',
      hour: 'numeric',
      minute: '2-digit',
    }).format(new Date(value));
  }

  private todayDate(): string {
    const now = new Date();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    return `${now.getFullYear()}-${month}-${day}`;
  }

  private nextHour(): string {
    const next = new Date();
    next.setHours(next.getHours() + 1, 0, 0, 0);
    const month = String(next.getMonth() + 1).padStart(2, '0');
    const day = String(next.getDate()).padStart(2, '0');
    const hour = String(next.getHours()).padStart(2, '0');
    return `${next.getFullYear()}-${month}-${day}T${hour}:00`;
  }

  private clearMessages(): void {
    this.errorMessage = '';
    this.notice = '';
  }

  private showError(error: unknown): void {
    const response = error instanceof HttpErrorResponse ? error : null;
    const responseMessage =
      typeof response?.error === 'object' &&
      response.error !== null &&
      'message' in response.error &&
      typeof response.error.message === 'string'
        ? response.error.message
        : typeof response?.error === 'string'
          ? response.error
          : null;
    this.errorMessage = responseMessage ??
      (response && response.status !== 0
        ? `OPD request failed (${response.status}). Please try again.`
        : 'Could not reach the OPD API. Check that the backend and database are running.');
    this.notice = '';
  }
}
