# 🏥 MediCare — Healthcare Appointment System

A complete, production-ready Healthcare Appointment System with a Spring Boot REST backend, MySQL database, and a responsive multi-page HTML/CSS/JS frontend.

---

## 📁 Project Structure

```
healthcare-system/
├── index.html                        ← Home page
├── frontend/
│   ├── css/
│   │   └── style.css                 ← Shared styles
│   ├── js/
│   │   └── app.js                    ← API client, auth, utilities
│   └── pages/
│       ├── register.html             ← Patient registration
│       ├── login.html                ← Login (patient + doctor)
│       ├── doctors.html              ← Doctor listing & search
│       ├── book-appointment.html     ← Appointment booking
│       ├── appointment-history.html  ← My appointments
│       └── contact.html              ← Contact & FAQ
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/healthcare/
│       ├── HealthcareApplication.java
│       ├── model/           ← Patient, Doctor, DoctorAvailability, Appointment
│       ├── repository/      ← JPA Repositories
│       ├── service/         ← AuthService, DoctorService, AppointmentService
│       ├── controller/      ← AuthController, DoctorController, AppointmentController
│       ├── security/        ← JwtUtils, JwtAuthFilter, CustomUserDetailsService
│       ├── config/          ← SecurityConfig
│       └── exception/       ← GlobalExceptionHandler
└── database/
    └── schema.sql           ← MySQL tables + seed data
```

---

## 🛠 Prerequisites

| Tool       | Version     |
|------------|-------------|
| Java       | 17+         |
| Maven      | 3.8+        |
| MySQL      | 8.0+        |
| Browser    | Modern      |

---

## 🚀 Setup Guide

### Step 1 — Database

```bash
# Log into MySQL
mysql -u root -p

# Run the schema script
source /path/to/healthcare-system/database/schema.sql
```

This creates the `healthcare_db` database with all tables and seeds 6 doctors with availability slots.

---

### Step 2 — Backend Configuration

Edit `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/healthcare_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD   # ← change this
```

---

### Step 3 — Start the Backend

```bash
cd backend
mvn spring-boot:run
```

Backend starts on **http://localhost:8080/api**

✅ Swagger UI: http://localhost:8080/api/swagger-ui.html

---

### Step 4 — Open the Frontend

Open `index.html` directly in your browser, **or** serve it with any static server:

```bash
# Using Python
cd healthcare-system
python3 -m http.server 5500

# Using Node.js
npx serve .
```

Then visit **http://localhost:5500**

---

## 🔐 API Endpoints

### Auth
| Method | Endpoint          | Body / Description        |
|--------|-------------------|---------------------------|
| POST   | /auth/register    | Register patient          |
| POST   | /auth/login       | Login → returns JWT token |

### Doctors (Public)
| Method | Endpoint                         | Description              |
|--------|----------------------------------|--------------------------|
| GET    | /doctors                         | All available doctors    |
| GET    | /doctors/{id}                    | Doctor by ID             |
| GET    | /doctors/search?q={keyword}      | Search doctors           |
| GET    | /doctors/specializations         | All specializations      |
| GET    | /doctors/{id}/availability       | Doctor's weekly schedule |
| GET    | /doctors/{id}/slots?date=YYYY-MM-DD | Available time slots  |

### Appointments (Auth Required)
| Method | Endpoint                          | Description             |
|--------|-----------------------------------|-------------------------|
| POST   | /appointments                     | Book appointment        |
| GET    | /appointments/my                  | My appointments         |
| GET    | /appointments/{id}                | Appointment by ID       |
| PATCH  | /appointments/{id}/confirm        | Confirm (Doctor only)   |
| PATCH  | /appointments/{id}/cancel         | Cancel                  |
| PATCH  | /appointments/{id}/complete       | Complete (Doctor only)  |

---

## 🧪 Demo Credentials

After running the schema, you can use:

| Role    | Email                       | Password    |
|---------|-----------------------------|-------------|
| Doctor  | dr.sharma@healthcare.com    | Doctor@123  |
| Doctor  | dr.mehta@healthcare.com     | Doctor@123  |
| Patient | *(register your own)*       | —           |

> **Note:** The seed SQL has a placeholder BCrypt hash for doctors. Replace it with a real hash for the `Doctor@123` password:
> ```
> $2a$12$wl8NaJSA...  (generate via BCryptPasswordEncoder)
> ```
> Or use the `/auth/register` endpoint with role DOCTOR temporarily if you add that field.

---

## 🗄 Database Tables

```sql
patients            -- Patient accounts
doctors             -- Doctor profiles
doctor_availability -- Weekly schedule per doctor
appointments        -- All booked appointments
```

Foreign keys:
- `appointments.patient_id` → `patients.id`
- `appointments.doctor_id`  → `doctors.id`
- `doctor_availability.doctor_id` → `doctors.id`

---

## 🎨 Frontend Pages

| Page                    | URL                                |
|-------------------------|------------------------------------|
| Home                    | `/index.html`                      |
| Register                | `/frontend/pages/register.html`    |
| Login                   | `/frontend/pages/login.html`       |
| Find Doctors            | `/frontend/pages/doctors.html`     |
| Book Appointment        | `/frontend/pages/book-appointment.html` |
| Appointment History     | `/frontend/pages/appointment-history.html` |
| Contact                 | `/frontend/pages/contact.html`     |

---

## 🏗 Architecture

```
Browser (HTML/CSS/JS)
        │  fetch() + JWT Bearer
        ▼
Spring Boot REST API (port 8080)
   ├── SecurityConfig (JWT stateless)
   ├── JwtAuthFilter
   ├── Controllers (MVC)
   ├── Services (Business logic)
   ├── Repositories (JPA)
        │
        ▼
    MySQL 8 (healthcare_db)
```

---

## ✨ Features

- ✅ JWT-based stateless authentication
- ✅ Role-based access (PATIENT / DOCTOR)
- ✅ Real-time slot availability generation
- ✅ Appointment conflict detection
- ✅ Full CRUD appointment management
- ✅ Doctor search and filter by specialization
- ✅ Responsive mobile-friendly UI
- ✅ Global exception handling
- ✅ OpenAPI / Swagger documentation
- ✅ MySQL with foreign key constraints
- ✅ BCrypt password hashing

---

## 📝 License
MIT — free for educational and commercial use.
