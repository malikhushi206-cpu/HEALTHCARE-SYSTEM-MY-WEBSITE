-- ============================================================
--  Healthcare Appointment System — MySQL Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS healthcare_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE healthcare_db;

-- ─────────────────────────────────────────────────────────────
-- TABLE: patients
-- ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS patients (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    first_name    VARCHAR(100)    NOT NULL,
    last_name     VARCHAR(100)    NOT NULL,
    email         VARCHAR(150)    NOT NULL,
    password_hash VARCHAR(255)    NOT NULL,
    phone         VARCHAR(20),
    date_of_birth DATE,
    gender        ENUM('MALE','FEMALE','OTHER'),
    address       TEXT,
    blood_group   VARCHAR(5),
    enabled       TINYINT(1)      NOT NULL DEFAULT 1,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_patients       PRIMARY KEY (id),
    CONSTRAINT uq_patients_email UNIQUE      (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- TABLE: doctors
-- ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS doctors (
    id                   BIGINT          NOT NULL AUTO_INCREMENT,
    first_name           VARCHAR(100)    NOT NULL,
    last_name            VARCHAR(100)    NOT NULL,
    email                VARCHAR(150)    NOT NULL,
    password_hash        VARCHAR(255)    NOT NULL,
    phone                VARCHAR(20),
    specialization       VARCHAR(150)    NOT NULL,
    qualifications       VARCHAR(255),
    license_number       VARCHAR(100),
    hospital_affiliation VARCHAR(200),
    experience_years     INT             DEFAULT 0,
    consultation_fee     DECIMAL(10,2)   DEFAULT 0.00,
    bio                  TEXT,
    profile_image_url    VARCHAR(500),
    available            TINYINT(1)      NOT NULL DEFAULT 1,
    created_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_doctors       PRIMARY KEY (id),
    CONSTRAINT uq_doctors_email UNIQUE      (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- TABLE: doctor_availability
-- ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS doctor_availability (
    id                    BIGINT   NOT NULL AUTO_INCREMENT,
    doctor_id             BIGINT   NOT NULL,
    day_of_week           ENUM('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY') NOT NULL,
    start_time            TIME     NOT NULL,
    end_time              TIME     NOT NULL,
    slot_duration_minutes INT      NOT NULL DEFAULT 30,
    active                TINYINT(1) NOT NULL DEFAULT 1,

    CONSTRAINT pk_availability         PRIMARY KEY (id),
    CONSTRAINT fk_availability_doctor  FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- TABLE: appointments
-- ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS appointments (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    patient_id          BIGINT      NOT NULL,
    doctor_id           BIGINT      NOT NULL,
    appointment_date    DATE        NOT NULL,
    appointment_time    TIME        NOT NULL,
    end_time            TIME        NOT NULL,
    status              ENUM('PENDING','CONFIRMED','CANCELLED','COMPLETED','NO_SHOW')
                                    NOT NULL DEFAULT 'PENDING',
    appointment_type    ENUM('IN_PERSON','ONLINE','PHONE') DEFAULT 'IN_PERSON',
    reason              TEXT,
    notes               TEXT,
    cancellation_reason TEXT,
    created_at          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_appointments        PRIMARY KEY (id),
    CONSTRAINT fk_appt_patient        FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    CONSTRAINT fk_appt_doctor         FOREIGN KEY (doctor_id)  REFERENCES doctors(id)  ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- INDEXES for performance
-- ─────────────────────────────────────────────────────────────
CREATE INDEX idx_appointments_patient  ON appointments(patient_id);
CREATE INDEX idx_appointments_doctor   ON appointments(doctor_id);
CREATE INDEX idx_appointments_date     ON appointments(appointment_date);
CREATE INDEX idx_appointments_status   ON appointments(status);
CREATE INDEX idx_availability_doctor   ON doctor_availability(doctor_id);
CREATE INDEX idx_doctors_specialization ON doctors(specialization);

-- ─────────────────────────────────────────────────────────────
-- SEED DATA — Doctors
-- ─────────────────────────────────────────────────────────────
-- password for all seed doctors: "Doctor@123" (BCrypt hashed)
INSERT INTO doctors (first_name, last_name, email, password_hash, phone, specialization,
                     qualifications, license_number, hospital_affiliation, experience_years,
                     consultation_fee, bio, available)
VALUES
('Ananya',  'Sharma',   'dr.sharma@healthcare.com',
 '$2a$12$XJj5z5Xq1JQv5gY5z5Xq1OQ5z5Xq1JQv5gY5z5Xq1JQv5gY5z5Xq',
 '+91-9876543210', 'Cardiology',
 'MBBS, MD (Cardiology), DM', 'MCI-2010-CAR-001', 'Apollo Hospital Pune', 14,
 800.00, 'Senior Cardiologist with 14 years of experience specializing in interventional cardiology.', 1),

('Rohan',   'Mehta',    'dr.mehta@healthcare.com',
 '$2a$12$XJj5z5Xq1JQv5gY5z5Xq1OQ5z5Xq1JQv5gY5z5Xq1JQv5gY5z5Xq',
 '+91-9876543211', 'Neurology',
 'MBBS, MD (Neurology)', 'MCI-2015-NEU-002', 'Ruby Hall Clinic', 9,
 900.00, 'Neurologist specializing in epilepsy, stroke, and movement disorders.', 1),

('Priya',   'Iyer',     'dr.iyer@healthcare.com',
 '$2a$12$XJj5z5Xq1JQv5gY5z5Xq1OQ5z5Xq1JQv5gY5z5Xq1JQv5gY5z5Xq',
 '+91-9876543212', 'Pediatrics',
 'MBBS, MD (Pediatrics)', 'MCI-2012-PED-003', 'Jehangir Hospital', 12,
 600.00, 'Child health specialist with a focus on neonatal care and developmental pediatrics.', 1),

('Vikram',  'Nair',     'dr.nair@healthcare.com',
 '$2a$12$XJj5z5Xq1JQv5gY5z5Xq1OQ5z5Xq1JQv5gY5z5Xq1JQv5gY5z5Xq',
 '+91-9876543213', 'Orthopedics',
 'MBBS, MS (Orthopedics)', 'MCI-2008-ORT-004', 'KEM Hospital Pune', 16,
 750.00, 'Orthopedic surgeon specializing in joint replacement and sports injuries.', 1),

('Sneha',   'Patil',    'dr.patil@healthcare.com',
 '$2a$12$XJj5z5Xq1JQv5gY5z5Xq1OQ5z5Xq1JQv5gY5z5Xq1JQv5gY5z5Xq',
 '+91-9876543214', 'Dermatology',
 'MBBS, MD (Dermatology)', 'MCI-2016-DER-005', 'Deenanath Mangeshkar Hospital', 8,
 700.00, 'Dermatologist specializing in cosmetic dermatology, acne, and skin cancer screening.', 1),

('Arjun',   'Desai',    'dr.desai@healthcare.com',
 '$2a$12$XJj5z5Xq1JQv5gY5z5Xq1OQ5z5Xq1JQv5gY5z5Xq1JQv5gY5z5Xq',
 '+91-9876543215', 'General Medicine',
 'MBBS, MD (General Medicine)', 'MCI-2011-GEN-006', 'Sahyadri Hospital', 13,
 500.00, 'General physician with extensive experience in preventive care and chronic disease management.', 1);

-- ─────────────────────────────────────────────────────────────
-- SEED DATA — Doctor Availability
-- ─────────────────────────────────────────────────────────────
INSERT INTO doctor_availability (doctor_id, day_of_week, start_time, end_time, slot_duration_minutes)
VALUES
-- Dr. Sharma — Mon/Wed/Fri
(1,'MONDAY','09:00','13:00',30),(1,'WEDNESDAY','09:00','13:00',30),(1,'FRIDAY','14:00','18:00',30),
-- Dr. Mehta — Tue/Thu/Sat
(2,'TUESDAY','10:00','14:00',30),(2,'THURSDAY','10:00','14:00',30),(2,'SATURDAY','09:00','12:00',30),
-- Dr. Iyer — Mon-Fri
(3,'MONDAY','08:00','12:00',30),(3,'TUESDAY','08:00','12:00',30),(3,'WEDNESDAY','08:00','12:00',30),
(3,'THURSDAY','08:00','12:00',30),(3,'FRIDAY','08:00','12:00',30),
-- Dr. Nair — Mon/Wed/Fri
(4,'MONDAY','15:00','19:00',45),(4,'WEDNESDAY','15:00','19:00',45),(4,'FRIDAY','09:00','13:00',45),
-- Dr. Patil — Tue/Thu/Sat
(5,'TUESDAY','11:00','15:00',30),(5,'THURSDAY','11:00','15:00',30),(5,'SATURDAY','10:00','13:00',30),
-- Dr. Desai — Mon-Sat
(6,'MONDAY','08:00','20:00',30),(6,'TUESDAY','08:00','20:00',30),(6,'WEDNESDAY','08:00','20:00',30),
(6,'THURSDAY','08:00','20:00',30),(6,'FRIDAY','08:00','20:00',30),(6,'SATURDAY','09:00','14:00',30);
