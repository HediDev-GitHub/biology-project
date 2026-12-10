package com.endlosoft.biolab.repository;

import com.endlosoft.biolab.model.Patient;

import java.util.List;
import java.util.Optional;

public interface PatientRepository {

    List<Patient> findAll();

    Optional<Patient> findById(int id);

    Patient save(Patient patient);

    void delete(int id);
}
