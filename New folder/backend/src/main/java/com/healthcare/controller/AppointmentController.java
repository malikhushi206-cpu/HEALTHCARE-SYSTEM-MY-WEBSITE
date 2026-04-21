package com.healthcare.controller;

import com.healthcare.model.Appointment;
import com.healthcare.service.AppointmentService;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService apptService;

    // ── Book ──────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<?> book(@RequestBody BookRequest req,
                                  @AuthenticationPrincipal UserDetails user) {
        Appointment a = apptService.book(
                user.getUsername(), req.doctorId,
                req.appointmentDate, req.appointmentTime,
                req.reason, req.appointmentType);
        return ResponseEntity.ok(ok("Appointment booked successfully", flatten(a)));
    }

    // ── My appointments ───────────────────────────────────────
    @GetMapping("/my")
    public ResponseEntity<?> myAppointments(@AuthenticationPrincipal UserDetails user) {
        boolean isDoctor = user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));
        var list = isDoctor
                ? apptService.getByDoctor(user.getUsername())
                : apptService.getByPatient(user.getUsername());
        return ResponseEntity.ok(ok(null, list.stream().map(this::flatten).toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable Long id) {
        return ResponseEntity.ok(ok(null, flatten(apptService.getById(id))));
    }

    // ── Status changes ────────────────────────────────────────
    @PatchMapping("/{id}/confirm")
    public ResponseEntity<?> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(ok("Appointment confirmed", flatten(apptService.confirm(id))));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable Long id,
                                    @RequestBody(required = false) CancelRequest req) {
        String reason = req != null ? req.reason : null;
        return ResponseEntity.ok(ok("Appointment cancelled", flatten(apptService.cancel(id, reason))));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<?> complete(@PathVariable Long id,
                                      @RequestBody(required = false) CompleteRequest req) {
        String notes = req != null ? req.notes : null;
        return ResponseEntity.ok(ok("Appointment completed", flatten(apptService.complete(id, notes))));
    }

    // ── Helpers ───────────────────────────────────────────────
    private Map<String, Object> flatten(Appointment a) {
        return Map.ofEntries(
                Map.entry("id",                  a.getId()),
                Map.entry("patientId",           a.getPatient().getId()),
                Map.entry("patientName",         a.getPatient().getFirstName() + " " + a.getPatient().getLastName()),
                Map.entry("doctorId",            a.getDoctor().getId()),
                Map.entry("doctorName",          "Dr. " + a.getDoctor().getFirstName() + " " + a.getDoctor().getLastName()),
                Map.entry("doctorSpecialization",a.getDoctor().getSpecialization()),
                Map.entry("appointmentDate",     a.getAppointmentDate().toString()),
                Map.entry("appointmentTime",     a.getAppointmentTime().toString()),
                Map.entry("endTime",             a.getEndTime().toString()),
                Map.entry("status",              a.getStatus().name()),
                Map.entry("appointmentType",     a.getAppointmentType().name()),
                Map.entry("reason",              a.getReason() != null ? a.getReason() : ""),
                Map.entry("notes",               a.getNotes() != null ? a.getNotes() : ""),
                Map.entry("createdAt",           a.getCreatedAt().toString())
        );
    }

    private Map<String, Object> ok(String msg, Object data) {
        return msg != null
                ? Map.of("success", true, "message", msg, "data", data)
                : Map.of("success", true, "data", data);
    }

    @Getter @Setter public static class BookRequest {
        public Long doctorId;
        public LocalDate appointmentDate;
        public LocalTime appointmentTime;
        public String reason;
        public Appointment.AppointmentType appointmentType;
    }
    @Getter @Setter public static class CancelRequest { public String reason; }
    @Getter @Setter public static class CompleteRequest { public String notes; }
}
