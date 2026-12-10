package com.endlosoft.biolab.repository;

import com.endlosoft.biolab.model.Measurement;

import java.util.List;

public interface MeasurementRepository {

    List<Measurement> findByPatientId(int patientId);

    Measurement save(Measurement measurement);

    void delete(int id);
}
