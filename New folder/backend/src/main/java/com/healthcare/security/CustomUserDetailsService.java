package com.healthcare.security;

import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final PatientRepository patientRepo;
    private final DoctorRepository  doctorRepo;

    /**
     * Email lookup — checks patients first, then doctors.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Try patient
        var patient = patientRepo.findByEmail(email);
        if (patient.isPresent()) {
            Patient p = patient.get();
            return User.builder()
                    .username(p.getEmail())
                    .password(p.getPasswordHash())
                    .authorities(List.of(new SimpleGrantedAuthority("ROLE_PATIENT")))
                    .accountLocked(!p.isEnabled())
                    .build();
        }
        // Try doctor
        var doctor = doctorRepo.findByEmail(email);
        if (doctor.isPresent()) {
            Doctor d = doctor.get();
            return User.builder()
                    .username(d.getEmail())
                    .password(d.getPasswordHash())
                    .authorities(List.of(new SimpleGrantedAuthority("ROLE_DOCTOR")))
                    .build();
        }
        throw new UsernameNotFoundException("No account found for: " + email);
    }
}
