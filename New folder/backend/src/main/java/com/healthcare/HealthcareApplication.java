package com.healthcare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HealthcareApplication {
    public static void main(String[] args) {
        SpringApplication.run(HealthcareApplication.class, args);
        System.out.println("\n✅  Healthcare Appointment System started!");
        System.out.println("📖  Swagger UI: http://localhost:8080/api/swagger-ui.html\n");
    }
}
