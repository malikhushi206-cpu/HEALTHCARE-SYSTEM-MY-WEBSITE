package com.healthcare.service;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.DoctorAvailability;
import com.healthcare.model.Patient;
import com.healthcare.repository.AppointmentRepository;
import com.healthcare.repository.DoctorAvailabilityRepository;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepo;
    private final PatientRepository patientRepo;
    private final DoctorRepository doctorRepo;
    private final DoctorAvailabilityRepository availRepo;

    // ── Book ──────────────────────────────────────────────────
    @Transactional
    public Appointment book(String patientEmail, Long doctorId,
            LocalDate date, LocalTime time, String reason,
            Appointment.AppointmentType type) {

        Patient patient = patientRepo.findByEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        Doctor doctor = doctorRepo.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Validate doctor is available on that day
        DayAvailability dayAvail = getDayAvailability(doctor, date, time);
        LocalTime endTime = time.plusMinutes(dayAvail.slotMins());

        // Check conflicts
        List<Appointment> conflicts = appointmentRepo.findConflicts(doctor, date, time, endTime);
        if (!conflicts.isEmpty())
            throw new IllegalStateException("Slot already booked. Please choose another time.");

        Appointment appt = Appointment.builder()
                .patient(patient).doctor(doctor)
                .appointmentDate(date).appointmentTime(time).endTime(endTime)
                .status(Appointment.Status.PENDING)
                .appointmentType(type != null ? type : Appointment.AppointmentType.IN_PERSON)
                .reason(reason)
                .build();
        return appointmentRepo.save(appt);
    }

    // ── My Appointments ───────────────────────────────────────
    public List<Appointment> getByPatient(String email) {
        Patient p = patientRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return appointmentRepo.findByPatientOrderByAppointmentDateDescAppointmentTimeDesc(p);
    }

    public List<Appointment> getByDoctor(String email) {
        Doctor d = doctorRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return appointmentRepo.findByDoctorOrderByAppointmentDateDescAppointmentTimeDesc(d);
    }

    public Appointment getById(Long id) {
        return appointmentRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found: " + id));
    }

    // ── Status updates ────────────────────────────────────────
    @Transactional
    public Appointment confirm(Long id) {
        return updateStatus(id, Appointment.Status.CONFIRMED);
    }

    @Transactional
    public Appointment cancel(Long id, String reason) {
        Appointment a = getById(id);
        a.setStatus(Appointment.Status.CANCELLED);
        a.setCancellationReason(reason);
        return appointmentRepo.save(a);
    }

    @Transactional
    public Appointment complete(Long id, String notes) {
        Appointment a = getById(id);
        a.setStatus(Appointment.Status.COMPLETED);
        a.setNotes(notes);
        return appointmentRepo.save(a);
    }

    private Appointment updateStatus(Long id, Appointment.Status status) {
        Appointment a = getById(id);
        a.setStatus(status);
        return appointmentRepo.save(a);
    }

    // ── Helpers ───────────────────────────────────────────────
    private record DayAvailability(int slotMins) {}

    private DayAvailability getDayAvailability(Doctor doctor, LocalDate date, LocalTime time) {
        return availRepo.findByDoctorAndActive(doctor, true).stream()
                .filter(a -> a.getDayOfWeek() == date.getDayOfWeek())
                .filter(a -> !time.isBefore(a.getStartTime())
                          && time.plusMinutes(a.getSlotDurationMinutes())
                                 .compareTo(a.getEndTime()) <= 0)
                .findFirst()
                .map(a -> new DayAvailability(a.getSlotDurationMinutes()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Doctor is not available at the selected time."));
    }
}
