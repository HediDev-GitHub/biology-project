package com.endlosoft.biolab.repository.mysql;

import com.endlosoft.biolab.database.DatabaseConnection;
import com.endlosoft.biolab.model.Measurement;
import com.endlosoft.biolab.model.MeasurementType;
import com.endlosoft.biolab.repository.MeasurementRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MySQLMeasurementRepository implements MeasurementRepository {

    private static final String INSERT_SQL =
            "INSERT INTO measurements (patient_id, technician_id, type, value, unit, measurement_date, notes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL =
            "UPDATE measurements SET patient_id = ?, technician_id = ?, type = ?, value = ?, "
                    + "unit = ?, measurement_date = ?, notes = ? WHERE id = ?";
    private static final String FIND_BY_PATIENT_ID_SQL =
            "SELECT id, patient_id, technician_id, type, value, unit, measurement_date, notes "
                    + "FROM measurements WHERE patient_id = ? ORDER BY measurement_date DESC";
    private static final String DELETE_SQL =
            "DELETE FROM measurements WHERE id = ?";

    @Override
    public List<Measurement> findByPatientId(int patientId) {
        List<Measurement> measurements = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_PATIENT_ID_SQL)) {
            statement.setInt(1, patientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    measurements.add(mapMeasurement(resultSet));
                }
                return measurements;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load measurements for patient with id " + patientId, e);
        }
    }

    @Override
    public Measurement save(Measurement measurement) {
        if (measurement.getId() == 0) {
            return insert(measurement);
        }
        return update(measurement);
    }

    @Override
    public void delete(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete measurement with id " + id, e);
        }
    }

    private Measurement insert(Measurement measurement) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            bindMeasurement(statement, measurement);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    measurement.setId(generatedKeys.getInt(1));
                }
            }
            return measurement;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save measurement", e);
        }
    }

    private Measurement update(Measurement measurement) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            bindMeasurement(statement, measurement);
            statement.setInt(8, measurement.getId());
            statement.executeUpdate();
            return measurement;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update measurement with id " + measurement.getId(), e);
        }
    }

    private void bindMeasurement(PreparedStatement statement, Measurement measurement) throws SQLException {
        statement.setInt(1, measurement.getPatientId());
        statement.setInt(2, measurement.getTechnicianId());
        statement.setString(3, measurement.getType() == null ? null : measurement.getType().name());
        statement.setDouble(4, measurement.getValue());
        statement.setString(5, measurement.getUnit());
        Timestamp date = measurement.getDate() == null ? null : Timestamp.valueOf(measurement.getDate());
        statement.setTimestamp(6, date);
        statement.setString(7, measurement.getNotes());
    }

    private Measurement mapMeasurement(ResultSet resultSet) throws SQLException {
        Timestamp date = resultSet.getTimestamp("measurement_date");
        return new Measurement(
                resultSet.getInt("id"),
                resultSet.getInt("patient_id"),
                resultSet.getInt("technician_id"),
                MeasurementType.valueOf(resultSet.getString("type")),
                resultSet.getDouble("value"),
                resultSet.getString("unit"),
                date == null ? null : date.toLocalDateTime(),
                resultSet.getString("notes"));
    }
}
