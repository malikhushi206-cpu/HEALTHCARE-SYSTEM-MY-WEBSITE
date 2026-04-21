package com.healthcare.dto;

import com.healthcare.model.Appointment;
import com.healthcare.model.Patient;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

// ── Auth DTOs ────────────────────────────────────────────────

class RegisterRequest {
    @NotBlank @Size(min=2,max=100) public String firstName;
    @NotBlank @Size(min=2,max=100) public String lastName;
    @NotBlank @Email                public String email;
    @NotBlank @Size(min=6)          public String password;
    public String phone;
    public LocalDate dateOfBirth;
    public Patient.Gender gender;
    public String bloodGroup;
}

class LoginRequest {
    @NotBlank public String email;
    @NotBlank public String password;
}

class AuthResponse {
    public String token;
    public String tokenType = "Bearer";
    public Long   id;
    public String email;
    public String firstName;
    public String lastName;
    public String role; // "PATIENT" | "DOCTOR"
}

// ── Doctor DTOs ──────────────────────────────────────────────

class DoctorResponse {
    public Long        id;
    public String      firstName, lastName, email, phone;
    public String      specialization, qualifications, licenseNumber;
    public String      hospitalAffiliation, bio;
    public Integer     experienceYears;
    public BigDecimal  consultationFee;
    public boolean     available;
    public List<AvailabilityResponse> availabilitySlots;
}

class AvailabilityRequest {
    @NotNull public DayOfWeek dayOfWeek;
    @NotNull public LocalTime startTime;
    @NotNull public LocalTime endTime;
    @Min(15) @Max(120) public Integer slotDurationMinutes = 30;
}

class AvailabilityResponse {
    public Long      id;
    public DayOfWeek dayOfWeek;
    public LocalTime startTime, endTime;
    public Integer   slotDurationMinutes;
    public boolean   active;
}

class TimeSlot {
    public LocalTime startTime, endTime;
    public boolean   available;
}

// ── Appointment DTOs ─────────────────────────────────────────

class BookAppointmentRequest {
    @NotNull                       public Long       doctorId;
    @NotNull @Future               public LocalDate  appointmentDate;
    @NotNull                       public LocalTime  appointmentTime;
    public String                  reason;
    public Appointment.AppointmentType appointmentType = Appointment.AppointmentType.IN_PERSON;
}

class AppointmentResponse {
    public Long                    id;
    public Long                    patientId;
    public String                  patientName;
    public Long                    doctorId;
    public String                  doctorName;
    public String                  doctorSpecialization;
    public LocalDate               appointmentDate;
    public LocalTime               appointmentTime, endTime;
    public Appointment.Status      status;
    public Appointment.AppointmentType appointmentType;
    public String                  reason, notes, cancellationReason;
    public LocalDateTime           createdAt;
}

class ApiResponse<T> {
    public boolean success;
    public String  message;
    public T       data;
    public LocalDateTime timestamp = LocalDateTime.now();

    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> r = new ApiResponse<>(); r.success=true; r.data=data; return r;
    }
    public static <T> ApiResponse<T> ok(String msg, T data) {
        ApiResponse<T> r = ok(data); r.message=msg; return r;
    }
    public static <T> ApiResponse<T> fail(String msg) {
        ApiResponse<T> r = new ApiResponse<>(); r.success=false; r.message=msg; return r;
    }
}
