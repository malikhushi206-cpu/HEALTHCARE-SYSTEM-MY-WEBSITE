package com.healthcare.repository;

import com.healthcare.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Doctor> findBySpecializationIgnoreCase(String specialization);
    List<Doctor> findByAvailable(boolean available);

    @Query("SELECT d FROM Doctor d WHERE " +
           "LOWER(d.specialization) LIKE LOWER(CONCAT('%',:kw,'%')) OR " +
           "LOWER(d.firstName) LIKE LOWER(CONCAT('%',:kw,'%')) OR " +
           "LOWER(d.lastName) LIKE LOWER(CONCAT('%',:kw,'%')) OR " +
           "LOWER(d.hospitalAffiliation) LIKE LOWER(CONCAT('%',:kw,'%'))")
    List<Doctor> search(@Param("kw") String keyword);

    @Query("SELECT DISTINCT d.specialization FROM Doctor d ORDER BY d.specialization")
    List<String> findAllSpecializations();
}
