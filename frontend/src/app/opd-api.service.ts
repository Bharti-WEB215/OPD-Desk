import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface Patient {
  id: number;
  name: string;
  gender: string;
  age: number;
  phone: string;
}

export interface Appointment {
  id: number;
  patientId: number;
  patientName: string;
  patientPhone: string;
  doctor: string;
  appointmentDateTime: string;
  status: 'BOOKED' | 'COMPLETED';
}

export interface Consultation {
  id: number;
  appointmentId: number;
  patientId: number;
  patientName: string;
  doctor: string;
  appointmentDateTime: string;
  bloodPressure: string;
  temperatureC: number;
  notes: string;
}

export interface AuthUser {
  username: string;
  role: string;
}

export interface AuthMode {
  demoMode: boolean;
}

@Injectable({ providedIn: 'root' })
export class OpdApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api';

  getAuthMode(): Observable<AuthMode> {
    return this.http.get<AuthMode>(`${this.baseUrl}/auth/mode`);
  }

  getCsrfToken(): Observable<{ token: string }> {
    return this.http.get<{ token: string }>(`${this.baseUrl}/auth/csrf`);
  }

  getCurrentUser(): Observable<AuthUser> {
    return this.http.get<AuthUser>(`${this.baseUrl}/auth/me`);
  }

  login(username: string, password?: string): Observable<{ authenticated: boolean }> {
    const form = new URLSearchParams({ username });
    if (password) form.set('password', password);
    return this.http.post<{ authenticated: boolean }>(
      `${this.baseUrl}/auth/login`,
      form.toString(),
      { headers: new HttpHeaders({ 'Content-Type': 'application/x-www-form-urlencoded' }) },
    );
  }

  logout(): Observable<{ authenticated: boolean }> {
    return this.http.post<{ authenticated: boolean }>(`${this.baseUrl}/auth/logout`, {});
  }

  getPatients(search = ''): Observable<Patient[]> {
    const params = search.trim() ? new HttpParams().set('search', search.trim()) : undefined;
    return this.http.get<Patient[]>(`${this.baseUrl}/patients`, { params });
  }

  createPatient(patient: Omit<Patient, 'id'>): Observable<Patient> {
    return this.http.post<Patient>(`${this.baseUrl}/patients`, patient);
  }

  getAppointments(date: string): Observable<Appointment[]> {
    const params = new HttpParams().set('date', date);
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments`, { params });
  }

  createAppointment(appointment: {
    patientId: number;
    doctor: string;
    appointmentDateTime: string;
  }): Observable<Appointment> {
    return this.http.post<Appointment>(`${this.baseUrl}/appointments`, appointment);
  }

  completeConsultation(appointmentId: number, consultation: {
    bloodPressure: string;
    temperatureC: number;
    notes: string;
  }): Observable<Consultation> {
    return this.http.post<Consultation>(
      `${this.baseUrl}/appointments/${appointmentId}/consultation`,
      consultation,
    );
  }

  getConsultations(patientId: number): Observable<Consultation[]> {
    return this.http.get<Consultation[]>(`${this.baseUrl}/patients/${patientId}/consultations`);
  }
}
