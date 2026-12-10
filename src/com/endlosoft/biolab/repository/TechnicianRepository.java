package com.endlosoft.biolab.repository;

import com.endlosoft.biolab.model.Technician;

import java.util.List;
import java.util.Optional;

public interface TechnicianRepository {

    List<Technician> findAll();

    Optional<Technician> findById(int id);

    Technician save(Technician technician);

    void delete(int id);
}
