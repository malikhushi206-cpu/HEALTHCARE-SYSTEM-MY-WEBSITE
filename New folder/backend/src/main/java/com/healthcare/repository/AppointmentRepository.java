package com.healthcare.repository;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientOrderByAppointmentDateDescAppointmentTimeDesc(Patient patient);
    List<Appointment> findByDoctorOrderByAppointmentDateDescAppointmentTimeDesc(Doctor doctor);
    List<Appointment> findByDoctorAndAppointmentDate(Doctor doctor, LocalDate date);

    @Query("SELECT a FROM Appointment a WHERE a.doctor = :doctor " +
           "AND a.appointmentDate = :date " +
           "AND a.status NOT IN (com.healthcare.model.Appointment.Status.CANCELLED) " +
           "AND (a.appointmentTime < :endTime AND a.endTime > :startTime)")
    List<Appointment> findConflicts(@Param("doctor") Doctor doctor,
                                    @Param("date") LocalDate date,
                                    @Param("startTime") LocalTime start,
                                    @Param("endTime") LocalTime end);

    long countByDoctorAndStatus(Doctor doctor, Appointment.Status status);
    long countByPatientAndStatus(Patient patient, Appointment.Status status);
}
