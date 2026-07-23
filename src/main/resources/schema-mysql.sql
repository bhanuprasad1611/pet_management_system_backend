-- MySQL Production Schema & Database Script for Pet Management System

CREATE DATABASE IF NOT EXISTS pet_db;
USE pet_db;

-- Table: users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: pets
CREATE TABLE IF NOT EXISTS pets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    species VARCHAR(50) NOT NULL,
    breed VARCHAR(100),
    age INT,
    gender VARCHAR(10),
    weight DOUBLE,
    microchip_id VARCHAR(50),
    photo_url VARCHAR(500),
    notes TEXT,
    owner_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Table: medical_records
CREATE TABLE IF NOT EXISTS medical_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id BIGINT NOT NULL,
    vet_id BIGINT NOT NULL,
    visit_date DATE NOT NULL,
    diagnosis TEXT NOT NULL,
    treatment TEXT,
    vaccine_name VARCHAR(100),
    next_due_date DATE,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE,
    FOREIGN KEY (vet_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Table: appointments
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    vet_id BIGINT,
    service_name VARCHAR(100) NOT NULL,
    appointment_date DATETIME NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (vet_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Table: pet_services
CREATE TABLE IF NOT EXISTS pet_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    price DOUBLE NOT NULL,
    duration_minutes INT DEFAULT 30,
    available BOOLEAN DEFAULT TRUE
);

-- Initial seed sample data
INSERT INTO pet_services (title, category, description, price, duration_minutes, available) VALUES
('Comprehensive Health Examination', 'Clinical', 'Full physical evaluation, vital signs check, and wellness assessment.', 49.99, 45, TRUE),
('Annual Rabies & Core Vaccination', 'Preventative', 'Core protective vaccines against rabies, distemper, and parvovirus.', 35.00, 20, TRUE),
('Full Deluxe Grooming & Bath', 'Grooming', 'Hydro-surge bath, nail trim, ear cleaning, and custom styling.', 65.00, 60, TRUE),
('Dental Scaling & Polishing', 'Dental', 'Ultrasonic tartar removal and protective enamel polishing under anesthesia.', 150.00, 90, TRUE),
('Overnight Luxury Boarding', 'Boarding', 'Spacious suite with climate control, outdoor playtime, and camera monitoring.', 40.00, 1440, TRUE);
