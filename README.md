# OPD Mini

A small OPD workflow demo with patient registration/search, appointment booking, and consultation summaries.

## Requirements

- Java 17 or newer
- Maven 3.9+
- Node.js 20.19+ and npm
- Docker Desktop (or a local MySQL 8 instance)

## Run locally

1. Start MySQL from the project root:

   ```powershell
   docker compose up -d
   ```

   The compose service creates `opd_demo` and the demo-only `opd` / `opd_demo` database credentials. For an existing MySQL instance, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` before starting the backend.

2. Start the Spring Boot API:

   ```powershell
   cd backend
   mvn spring-boot:run
   ```

   The API listens on `http://localhost:8080`. Hibernate creates/updates the demo tables automatically.

3. In a separate terminal, install and start Angular:

   ```powershell
   cd frontend
   npm install
   npm start
   ```

   Open `http://localhost:4200`. The Angular development server proxies `/api` requests to the backend.

## Workflow

1. Register a patient. Phone numbers are unique.
2. Book a visit by selecting the patient, entering a doctor name, and choosing a date/time. The appointment screen lists the selected day's visits (today by default).
3. On the Consultation screen, select a booked visit, enter blood pressure and temperature, optionally add notes, and mark the visit complete. Select a patient to view their completed visit history.

## REST API

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/patients?search=` | List patients; optional name/phone search |
| `POST` | `/api/patients` | Register a patient |
| `GET` | `/api/appointments?date=YYYY-MM-DD` | List appointments for a date (today by default) |
| `POST` | `/api/appointments` | Book an appointment |
| `POST` | `/api/appointments/{id}/consultation` | Save vitals/notes and complete the appointment |
| `GET` | `/api/patients/{id}/consultations` | List completed consultations for a patient |

This is a demo application, not a production medical-record system. Authentication, authorization, audit logging, and production-grade patient-data protection are intentionally out of scope.
