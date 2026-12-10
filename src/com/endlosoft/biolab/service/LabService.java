package com.endlosoft.biolab.service;

import com.endlosoft.biolab.model.Measurement;
import com.endlosoft.biolab.model.Patient;
import com.endlosoft.biolab.model.Technician;
import com.endlosoft.biolab.repository.MeasurementRepository;
import com.endlosoft.biolab.repository.PatientRepository;
import com.endlosoft.biolab.repository.TechnicianRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class LabService {

    private final PatientRepository patientRepository;
    private final TechnicianRepository technicianRepository;
    private final MeasurementRepository measurementRepository;

    public LabService(PatientRepository patientRepository,
                      TechnicianRepository technicianRepository,
                      MeasurementRepository measurementRepository) {
        this.patientRepository = Objects.requireNonNull(patientRepository, "patientRepository is required.");
        this.technicianRepository = Objects.requireNonNull(technicianRepository, "technicianRepository is required.");
        this.measurementRepository = Objects.requireNonNull(measurementRepository, "measurementRepository is required.");
    }

    public Patient registerPatient(Patient patient) {
        validatePatient(patient);
        return patientRepository.save(patient);
    }

    public Technician registerTechnician(Technician technician) {
        validateTechnician(technician);
        return technicianRepository.save(technician);
    }

    public Measurement addMeasurement(Measurement measurement) {
        validateMeasurement(measurement);
        requirePositiveId(measurement.getPatientId(), "Patient id");
        requirePositiveId(measurement.getTechnicianId(), "Technician id");

        if (patientRepository.findById(measurement.getPatientId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "Patient not found with id " + measurement.getPatientId() + ".");
        }
        if (technicianRepository.findById(measurement.getTechnicianId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "Technician not found with id " + measurement.getTechnicianId() + ".");
        }

        Measurement measurementToSave = measurement;
        if (measurement.getDate() == null) {
            measurementToSave = new Measurement(
                    measurement.getId(),
                    measurement.getPatientId(),
                    measurement.getTechnicianId(),
                    measurement.getType(),
                    measurement.getValue(),
                    measurement.getUnit(),
                    LocalDateTime.now(),
                    measurement.getNotes());
        }
        return measurementRepository.save(measurementToSave);
    }

    public List<Patient> getPatients() {
        return patientRepository.findAll();
    }

    public Optional<Patient> getPatientById(int id) {
        requirePositiveId(id, "Patient id");
        return patientRepository.findById(id);
    }

    public List<Technician> getTechnicians() {
        return technicianRepository.findAll();
    }

    public Optional<Technician> getTechnicianById(int id) {
        requirePositiveId(id, "Technician id");
        return technicianRepository.findById(id);
    }

    public List<Measurement> getPatientMeasurements(int patientId) {
        requirePositiveId(patientId, "Patient id");
        return measurementRepository.findByPatientId(patientId);
    }

    public void deletePatient(int id) {
        requirePositiveId(id, "Patient id");
        patientRepository.delete(id);
    }

    public void deleteTechnician(int id) {
        requirePositiveId(id, "Technician id");
        technicianRepository.delete(id);
    }

    public void deleteMeasurement(int id) {
        requirePositiveId(id, "Measurement id");
        measurementRepository.delete(id);
    }

    private void validatePatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient is required.");
        }
        requireNonBlank(patient.getFirstName(), "First name");
        requireNonBlank(patient.getLastName(), "Last name");
        requireNonBlank(patient.getPhone(), "Phone");
        validatePhone(patient.getPhone());
        requireNonBlank(patient.getGender(), "Gender");
        requireNonBlank(patient.getAddress(), "Address");
        if (patient.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth is required.");
        }
        if (patient.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
    }

    private void validateTechnician(Technician technician) {
        if (technician == null) {
            throw new IllegalArgumentException("Technician is required.");
        }
        requireNonBlank(technician.getFirstName(), "First name");
        requireNonBlank(technician.getLastName(), "Last name");
        requireNonBlank(technician.getPhone(), "Phone");
        validatePhone(technician.getPhone());
        requireNonBlank(technician.getSpecialization(), "Specialization");
    }

    private void validateMeasurement(Measurement measurement) {
        if (measurement == null) {
            throw new IllegalArgumentException("Measurement is required.");
        }
        if (measurement.getType() == null) {
            throw new IllegalArgumentException("Measurement type is required.");
        }
        requireNonBlank(measurement.getUnit(), "Unit");
        if (Double.isNaN(measurement.getValue())
                || Double.isInfinite(measurement.getValue())
                || measurement.getValue() <= 0) {
            throw new IllegalArgumentException("Measurement value must be greater than zero.");
        }
    }

    private void validatePhone(String phone) {
        long digitCount = phone.chars().filter(Character::isDigit).count();
        if (digitCount < 7) {
            throw new IllegalArgumentException("Phone must contain at least 7 digits.");
        }
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    private void requirePositiveId(int id, String fieldName) {
        if (id <= 0) {
            throw new IllegalArgumentException(fieldName + " must be a positive id.");
        }
    }
}
