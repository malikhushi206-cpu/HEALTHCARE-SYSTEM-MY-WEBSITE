package com.healthcare.service;

import com.healthcare.model.Patient;
import com.healthcare.repository.DoctorRepository;
import com.healthcare.repository.PatientRepository;
import com.healthcare.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PatientRepository patientRepo;
    private final DoctorRepository  doctorRepo;
    private final PasswordEncoder   encoder;
    private final AuthenticationManager authManager;
    private final JwtUtils          jwtUtils;
    private final com.healthcare.security.CustomUserDetailsService uds;

    // ── Register Patient ──────────────────────────────────────
    @Transactional
    public Map<String, Object> registerPatient(
            String firstName, String lastName, String email, String password,
            String phone, LocalDate dob, String gender, String bloodGroup) {

        if (patientRepo.existsByEmail(email))
            throw new IllegalArgumentException("Email already registered");

        Patient p = Patient.builder()
                .firstName(firstName).lastName(lastName)
                .email(email).passwordHash(encoder.encode(password))
                .phone(phone).dateOfBirth(dob)
                .gender(gender != null ? Patient.Gender.valueOf(gender.toUpperCase()) : null)
                .bloodGroup(bloodGroup)
                .build();
        patientRepo.save(p);

        UserDetails ud = uds.loadUserByUsername(email);
        return buildAuthMap(p.getId(), email, firstName, lastName, "PATIENT", jwtUtils.generate(ud));
    }

    // ── Login ─────────────────────────────────────────────────
    public Map<String, Object> login(String email, String password) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));

        UserDetails ud = uds.loadUserByUsername(email);
        String role = ud.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");

        if ("PATIENT".equals(role)) {
            Patient p = patientRepo.findByEmail(email).orElseThrow();
            return buildAuthMap(p.getId(), email, p.getFirstName(), p.getLastName(), role, jwtUtils.generate(ud));
        } else {
            var d = doctorRepo.findByEmail(email).orElseThrow();
            return buildAuthMap(d.getId(), email, d.getFirstName(), d.getLastName(), role, jwtUtils.generate(ud));
        }
    }

    private Map<String, Object> buildAuthMap(Long id, String email,
            String firstName, String lastName, String role, String token) {
        return Map.of(
                "token",     token,
                "tokenType", "Bearer",
                "id",        id,
                "email",     email,
                "firstName", firstName,
                "lastName",  lastName,
                "role",      role);
    }
}
