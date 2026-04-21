package com.healthcare.controller;

import com.healthcare.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ── Register ──────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        Map<String, Object> result = authService.registerPatient(
                req.firstName, req.lastName, req.email, req.password,
                req.phone, req.dateOfBirth, req.gender, req.bloodGroup);
        return ResponseEntity.ok(Map.of("success", true, "message",
                "Registration successful", "data", result));
    }

    // ── Login ─────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            Map<String, Object> result = authService.login(req.email, req.password);
            return ResponseEntity.ok(Map.of("success", true, "data", result));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(
                    Map.of("success", false, "message", "Invalid email or password"));
        }
    }

    // ── Inner request classes ─────────────────────────────────
    @Getter @Setter
    public static class RegisterRequest {
        @NotBlank public String firstName;
        @NotBlank public String lastName;
        @Email @NotBlank public String email;
        @NotBlank @Size(min = 6) public String password;
        public String phone;
        public LocalDate dateOfBirth;
        public String gender;
        public String bloodGroup;
    }

    @Getter @Setter
    public static class LoginRequest {
        @Email @NotBlank public String email;
        @NotBlank public String password;
    }
}
