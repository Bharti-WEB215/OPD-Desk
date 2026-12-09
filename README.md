# OPD Mini

A small OPD workflow demo with patient registration/search, appointment booking, and consultation summaries.

## Requirements

- Java 25 or newer
- Maven 3.9+
- Node.js 20.19+ and npm
- Docker Desktop (or a local MySQL 8 instance)

## Run locally

### Local demo without a password

For a local walkthrough with synthetic data only, start the backend with the `demo` profile:

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

This profile binds the API to `127.0.0.1`, uses a temporary in-memory H2 database, and accepts any non-empty username without a password. Demo data is erased when the backend stops. Do not use this profile with real patient information or expose it to a network.

Start the frontend as described below and open `http://localhost:4200`.

### Staff login with MySQL

1. Start MySQL from the project root:

   ```powershell
   docker compose up -d
   ```

   The compose service creates `opd_demo` and the demo-only `opd` / `opd_demo` database credentials. For an existing MySQL instance, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` before starting the backend.

2. Configure a first staff account, then start the Spring Boot API. Use a unique username and a strong password of at least 12 characters; do not commit these values:

   ```powershell
   $env:OPD_ADMIN_USERNAME = "clinic-admin"
   $env:OPD_ADMIN_PASSWORD = "<your strong password>"
   cd backend
   mvn spring-boot:run
   ```

   The API listens on `http://localhost:8080`. Hibernate creates/updates the demo tables automatically, and the configured administrator is stored in MySQL with a BCrypt password hash. If no account variables are set, the API starts without a staff account and sign-in is unavailable until one is configured.

3. In a separate terminal, install and start Angular:

   ```powershell
   cd frontend
   npm install
   npm start
   ```

   Open `http://localhost:4200`. The Angular development server proxies `/api` requests to the backend.

## Workflow

1. Sign in with the configured staff account.
2. Register a patient. Phone numbers are unique.
3. Book a visit by selecting the patient, entering a doctor name, and choosing a date/time.
4. On the Consultation screen, select a booked visit, enter blood pressure and temperature, optionally add notes, and mark the visit complete.

## REST API

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/auth/csrf` | Initialize the CSRF cookie for the browser session |
| `GET` | `/api/auth/mode` | Report whether the backend is in local demo mode |
| `POST` | `/api/auth/login` | Sign in with a staff account |
| `GET` | `/api/auth/me` | Return the current staff identity |
| `POST` | `/api/auth/logout` | End the current staff session |
| `GET` | `/api/patients?search=` | List patients; optional name/phone search |
| `POST` | `/api/patients` | Register a patient |
| `GET` | `/api/appointments?date=YYYY-MM-DD` | List appointments for a date (today by default) |
| `POST` | `/api/appointments` | Book an appointment |
| `POST` | `/api/appointments/{id}/consultation` | Save vitals/notes and complete the appointment |
| `GET` | `/api/patients/{id}/consultations` | List completed consultations for a patient |

This is a demo application, not a production medical-record system. It includes staff authentication and basic session/CSRF protection, but not audit logging, role-specific authorization, or production-grade patient-data protection.
