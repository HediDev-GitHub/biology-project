package com.endlosoft.biolab.repository.mysql;

import com.endlosoft.biolab.database.DatabaseConnection;
import com.endlosoft.biolab.model.Technician;
import com.endlosoft.biolab.repository.TechnicianRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLTechnicianRepository implements TechnicianRepository {

    private static final String INSERT_SQL =
            "INSERT INTO technicians (first_name, last_name, phone, specialization) "
                    + "VALUES (?, ?, ?, ?)";
    private static final String UPDATE_SQL =
            "UPDATE technicians SET first_name = ?, last_name = ?, phone = ?, "
                    + "specialization = ? WHERE id = ?";
    private static final String FIND_ALL_SQL =
            "SELECT id, first_name, last_name, phone, specialization "
                    + "FROM technicians ORDER BY last_name, first_name";
    private static final String FIND_BY_ID_SQL =
            "SELECT id, first_name, last_name, phone, specialization "
                    + "FROM technicians WHERE id = ?";
    private static final String DELETE_SQL =
            "DELETE FROM technicians WHERE id = ?";

    @Override
    public List<Technician> findAll() {
        List<Technician> technicians = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                technicians.add(mapTechnician(resultSet));
            }
            return technicians;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load technicians", e);
        }
    }

    @Override
    public Optional<Technician> findById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTechnician(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load technician with id " + id, e);
        }
    }

    @Override
    public Technician save(Technician technician) {
        if (technician.getId() == 0) {
            return insert(technician);
        }
        return update(technician);
    }

    @Override
    public void delete(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to delete technician with id " + id
                            + ". The technician may still have recorded measurements.", e);
        }
    }

    private Technician insert(Technician technician) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            bindTechnician(statement, technician);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    technician.setId(generatedKeys.getInt(1));
                }
            }
            return technician;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save technician", e);
        }
    }

    private Technician update(Technician technician) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            bindTechnician(statement, technician);
            statement.setInt(5, technician.getId());
            statement.executeUpdate();
            return technician;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update technician with id " + technician.getId(), e);
        }
    }

    private void bindTechnician(PreparedStatement statement, Technician technician) throws SQLException {
        statement.setString(1, technician.getFirstName());
        statement.setString(2, technician.getLastName());
        statement.setString(3, technician.getPhone());
        statement.setString(4, technician.getSpecialization());
    }

    private Technician mapTechnician(ResultSet resultSet) throws SQLException {
        return new Technician(
                resultSet.getInt("id"),
                resultSet.getString("first_name"),
                resultSet.getString("last_name"),
                resultSet.getString("phone"),
                resultSet.getString("specialization"));
    }
}
