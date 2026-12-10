CREATE DATABASE IF NOT EXISTS biolab_manager
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE biolab_manager;

CREATE TABLE IF NOT EXISTS patients (
    id INT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS technicians (
    id INT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS measurements (
    id INT NOT NULL AUTO_INCREMENT,
    patient_id INT NOT NULL,
    technician_id INT NOT NULL,
    type VARCHAR(50) NOT NULL,
    value DECIMAL(10, 2) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    measurement_date DATETIME NOT NULL,
    notes TEXT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_measurements_patient
        FOREIGN KEY (patient_id) REFERENCES patients (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_measurements_technician
        FOREIGN KEY (technician_id) REFERENCES technicians (id)
) ENGINE = InnoDB;
