package com.healthcare.repository;

import com.healthcare.model.Doctor;
import com.healthcare.model.DoctorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, Long> {
    List<DoctorAvailability> findByDoctorAndActive(Doctor doctor, boolean active);
    List<DoctorAvailability> findByDoctor(Doctor doctor);
    Optional<DoctorAvailability> findByDoctorAndDayOfWeek(Doctor doctor, DayOfWeek day);
}
