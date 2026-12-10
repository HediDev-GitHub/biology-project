package com.endlosoft.biolab.repository.mysql;

import com.endlosoft.biolab.database.DatabaseConnection;
import com.endlosoft.biolab.model.Patient;
import com.endlosoft.biolab.repository.PatientRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLPatientRepository implements PatientRepository {

    private static final String INSERT_SQL =
            "INSERT INTO patients (first_name, last_name, phone, date_of_birth, gender, address) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL =
            "UPDATE patients SET first_name = ?, last_name = ?, phone = ?, "
                    + "date_of_birth = ?, gender = ?, address = ? WHERE id = ?";
    private static final String FIND_ALL_SQL =
            "SELECT id, first_name, last_name, phone, date_of_birth, gender, address "
                    + "FROM patients ORDER BY last_name, first_name";
    private static final String FIND_BY_ID_SQL =
            "SELECT id, first_name, last_name, phone, date_of_birth, gender, address "
                    + "FROM patients WHERE id = ?";
    private static final String DELETE_SQL =
            "DELETE FROM patients WHERE id = ?";

    @Override
    public List<Patient> findAll() {
        List<Patient> patients = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                patients.add(mapPatient(resultSet));
            }
            return patients;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load patients", e);
        }
    }

    @Override
    public Optional<Patient> findById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapPatient(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load patient with id " + id, e);
        }
    }

    @Override
    public Patient save(Patient patient) {
        if (patient.getId() == 0) {
            return insert(patient);
        }
        return update(patient);
    }

    @Override
    public void delete(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete patient with id " + id, e);
        }
    }

    private Patient insert(Patient patient) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            bindPatient(statement, patient);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    patient.setId(generatedKeys.getInt(1));
                }
            }
            return patient;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save patient", e);
        }
    }

    private Patient update(Patient patient) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            bindPatient(statement, patient);
            statement.setInt(7, patient.getId());
            statement.executeUpdate();
            return patient;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update patient with id " + patient.getId(), e);
        }
    }

    private void bindPatient(PreparedStatement statement, Patient patient) throws SQLException {
        statement.setString(1, patient.getFirstName());
        statement.setString(2, patient.getLastName());
        statement.setString(3, patient.getPhone());
        Date dateOfBirth = patient.getDateOfBirth() == null ? null : Date.valueOf(patient.getDateOfBirth());
        statement.setDate(4, dateOfBirth);
        statement.setString(5, patient.getGender());
        statement.setString(6, patient.getAddress());
    }

    private Patient mapPatient(ResultSet resultSet) throws SQLException {
        Date dateOfBirth = resultSet.getDate("date_of_birth");
        return new Patient(
                resultSet.getInt("id"),
                resultSet.getString("first_name"),
                resultSet.getString("last_name"),
                resultSet.getString("phone"),
                dateOfBirth == null ? null : dateOfBirth.toLocalDate(),
                resultSet.getString("gender"),
                resultSet.getString("address"));
    }
}
