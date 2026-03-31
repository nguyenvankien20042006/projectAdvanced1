package com.cyber.dao.jdbc;

import com.cyber.dao.BookingDao;
import com.cyber.model.Booking;
import com.cyber.model.enums.BookingStatus;
import com.cyber.util.ConnectionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookingDao implements BookingDao {
    @Override
    public Booking create(Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings(customer_id, pc_station_id, start_time, end_time, status, estimated_amount) VALUES (?, ?, ?, ?, ?, ?)";
        try (var connection = ConnectionManager.getConnection();
             var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, booking.getCustomerId());
            statement.setLong(2, booking.getPcStationId());
            statement.setTimestamp(3, Timestamp.valueOf(booking.getStartTime()));
            statement.setTimestamp(4, Timestamp.valueOf(booking.getEndTime()));
            statement.setString(5, booking.getStatus().name());
            statement.setBigDecimal(6, booking.getEstimatedAmount());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    booking.setId(generatedKeys.getLong(1));
                }
            }
            return booking;
        }
    }

    @Override
    public boolean existsConflict(long pcStationId, LocalDateTime startTime, LocalDateTime endTime) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM bookings
                WHERE pc_station_id = ?
                AND status IN ('PENDING', 'CONFIRMED', 'SERVING')
                AND start_time < ?
                AND end_time > ?
                """;
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, pcStationId);
            statement.setTimestamp(2, Timestamp.valueOf(endTime));
            statement.setTimestamp(3, Timestamp.valueOf(startTime));
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1) > 0;
            }
        }
    }

    @Override
    public List<Booking> findByCustomerId(long customerId) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE customer_id = ? ORDER BY start_time DESC";
        List<Booking> bookings = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bookings.add(mapRow(resultSet));
                }
            }
        }
        return bookings;
    }

    @Override
    public List<Booking> findAll() throws SQLException {
        String sql = "SELECT * FROM bookings ORDER BY start_time DESC";
        List<Booking> bookings = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                bookings.add(mapRow(resultSet));
            }
        }
        return bookings;
    }

    @Override
    public Optional<Booking> findById(long id) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE id = ?";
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
    public void updateStatus(long id, BookingStatus status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setLong(2, id);
            statement.executeUpdate();
        }
    }

    private Booking mapRow(ResultSet resultSet) throws SQLException {
        return new Booking(
                resultSet.getLong("id"),
                resultSet.getLong("customer_id"),
                resultSet.getLong("pc_station_id"),
                resultSet.getTimestamp("start_time").toLocalDateTime(),
                resultSet.getTimestamp("end_time").toLocalDateTime(),
                BookingStatus.valueOf(resultSet.getString("status")),
                resultSet.getBigDecimal("estimated_amount")
        );
    }
}
