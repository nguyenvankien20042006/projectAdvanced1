package com.cyber.dao;

import com.cyber.model.Booking;
import com.cyber.model.enums.BookingStatus;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingDao {
    Booking create(Booking booking) throws SQLException;

    boolean existsConflict(long pcStationId, LocalDateTime startTime, LocalDateTime endTime) throws SQLException;

    List<Booking> findByCustomerId(long customerId) throws SQLException;

    List<Booking> findAll() throws SQLException;

    Optional<Booking> findById(long id) throws SQLException;

    void updateStatus(long id, BookingStatus status) throws SQLException;
}
