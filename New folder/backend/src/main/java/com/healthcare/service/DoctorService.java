package com.healthcare.service;

import com.healthcare.model.Doctor;
import com.healthcare.model.DoctorAvailability;
import com.healthcare.repository.DoctorAvailabilityRepository;
import com.healthcare.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepo;
    private final DoctorAvailabilityRepository availRepo;

    public List<Doctor> getAll() { return doctorRepo.findAll(); }
    public List<Doctor> getAvailable() { return doctorRepo.findByAvailable(true); }
    public Doctor getById(Long id) {
        return doctorRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found: " + id));
    }
    public List<Doctor> search(String keyword) { return doctorRepo.search(keyword); }
    public List<Doctor> bySpecialization(String spec) {
        return doctorRepo.findBySpecializationIgnoreCase(spec);
    }
    public List<String> getSpecializations() { return doctorRepo.findAllSpecializations(); }

    // ── Availability ──────────────────────────────────────────
    public List<DoctorAvailability> getAvailability(Long doctorId) {
        Doctor doc = getById(doctorId);
        return availRepo.findByDoctorAndActive(doc, true);
    }

    @Transactional
    public DoctorAvailability addAvailability(Long doctorId, DayOfWeek day,
            LocalTime start, LocalTime end, int slotMins) {
        Doctor doc = getById(doctorId);
        DoctorAvailability av = DoctorAvailability.builder()
                .doctor(doc).dayOfWeek(day)
                .startTime(start).endTime(end)
                .slotDurationMinutes(slotMins)
                .build();
        return availRepo.save(av);
    }

    @Transactional
    public void deleteAvailability(Long availId) {
        availRepo.deleteById(availId);
    }

    /** Generate all time slots for a doctor on a given date */
    public List<Map<String, Object>> getSlots(Long doctorId, LocalDate date) {
        Doctor doc = getById(doctorId);
        DayOfWeek day = date.getDayOfWeek();

        return availRepo.findByDoctorAndActive(doc, true).stream()
                .filter(a -> a.getDayOfWeek() == day)
                .flatMap(a -> {
                    List<Map<String, Object>> slots = new ArrayList<>();
                    LocalTime cursor = a.getStartTime();
                    while (cursor.plusMinutes(a.getSlotDurationMinutes())
                            .compareTo(a.getEndTime()) <= 0) {
                        LocalTime slotEnd = cursor.plusMinutes(a.getSlotDurationMinutes());
                        slots.add(Map.of(
                                "startTime", cursor.toString(),
                                "endTime",   slotEnd.toString(),
                                "available", true));
                        cursor = slotEnd;
                    }
                    return slots.stream();
                }).toList();
    }
}
