package com.healthcare.controller;

import com.healthcare.model.Doctor;
import com.healthcare.model.DoctorAvailability;
import com.healthcare.service.DoctorService;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<?> all() {
        return ok(doctorService.getAvailable());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable Long id) {
        return ok(doctorService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String q) {
        return ok(doctorService.search(q));
    }

    @GetMapping("/specializations")
    public ResponseEntity<?> specializations() {
        return ok(doctorService.getSpecializations());
    }

    @GetMapping("/by-specialization")
    public ResponseEntity<?> bySpec(@RequestParam String spec) {
        return ok(doctorService.bySpecialization(spec));
    }

    // ── Availability ──────────────────────────────────────────
    @GetMapping("/{id}/availability")
    public ResponseEntity<?> availability(@PathVariable Long id) {
        return ok(doctorService.getAvailability(id));
    }

    @GetMapping("/{id}/slots")
    public ResponseEntity<?> slots(@PathVariable Long id,
                                   @RequestParam String date) {
        return ok(doctorService.getSlots(id, LocalDate.parse(date)));
    }

    @PostMapping("/{id}/availability")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> addAvailability(@PathVariable Long id,
                                             @RequestBody AvailabilityRequest req) {
        DoctorAvailability av = doctorService.addAvailability(
                id, req.dayOfWeek, req.startTime, req.endTime, req.slotDurationMinutes);
        return ok(av);
    }

    @DeleteMapping("/availability/{availId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> deleteAvailability(@PathVariable Long availId) {
        doctorService.deleteAvailability(availId);
        return ok("Availability slot removed");
    }

    private ResponseEntity<Map<String, Object>> ok(Object data) {
        return ResponseEntity.ok(Map.of("success", true, "data", data));
    }

    @Getter @Setter
    public static class AvailabilityRequest {
        public DayOfWeek dayOfWeek;
        public LocalTime startTime;
        public LocalTime endTime;
        public int slotDurationMinutes = 30;
    }
}
