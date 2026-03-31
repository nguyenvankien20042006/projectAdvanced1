package com.cyber.dao.jdbc;

import com.cyber.dao.PcStationDao;
import com.cyber.model.PcStation;
import com.cyber.model.enums.AreaType;
import com.cyber.model.enums.PcStatus;
import com.cyber.util.ConnectionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcPcStationDao implements PcStationDao {
    @Override
    public PcStation create(PcStation pcStation) throws SQLException {
        String sql = "INSERT INTO pc_stations(station_code, area_type, configuration, hourly_rate, status) VALUES (?, ?, ?, ?, ?)";
        try (var connection = ConnectionManager.getConnection();
             var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, pcStation.getStationCode());
            statement.setString(2, pcStation.getAreaType().name());
            statement.setString(3, pcStation.getConfiguration());
            statement.setBigDecimal(4, pcStation.getHourlyRate());
            statement.setString(5, pcStation.getStatus().name());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    pcStation.setId(generatedKeys.getLong(1));
                }
            }
            return pcStation;
        }
    }

    @Override
    public List<PcStation> findAll() throws SQLException {
        String sql = "SELECT * FROM pc_stations ORDER BY id";
        List<PcStation> stations = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                stations.add(mapRow(resultSet));
            }
        }
        return stations;
    }

    @Override
    public List<PcStation> findAvailableByArea(AreaType areaType) throws SQLException {
        String sql = "SELECT * FROM pc_stations WHERE area_type = ? AND status = 'AVAILABLE' ORDER BY id";
        List<PcStation> stations = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, areaType.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    stations.add(mapRow(resultSet));
                }
            }
        }
        return stations;
    }

    @Override
    public Optional<PcStation> findById(long id) throws SQLException {
        String sql = "SELECT * FROM pc_stations WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public void update(PcStation pcStation) throws SQLException {
        String sql = "UPDATE pc_stations SET station_code = ?, area_type = ?, configuration = ?, hourly_rate = ?, status = ? WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pcStation.getStationCode());
            statement.setString(2, pcStation.getAreaType().name());
            statement.setString(3, pcStation.getConfiguration());
            statement.setBigDecimal(4, pcStation.getHourlyRate());
            statement.setString(5, pcStation.getStatus().name());
            statement.setLong(6, pcStation.getId());
            statement.executeUpdate();
        }
    }

    @Override
    public void updateStatus(long id, PcStatus status) throws SQLException {
        String sql = "UPDATE pc_stations SET status = ? WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setLong(2, id);
            statement.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM pc_stations WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    private PcStation mapRow(ResultSet resultSet) throws SQLException {
        return new PcStation(
                resultSet.getLong("id"),
                resultSet.getString("station_code"),
                AreaType.valueOf(resultSet.getString("area_type")),
                resultSet.getString("configuration"),
                resultSet.getBigDecimal("hourly_rate"),
                PcStatus.valueOf(resultSet.getString("status"))
        );
    }
}
