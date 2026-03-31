package com.cyber.model;

import com.cyber.model.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Booking {
    private long id;
    private long customerId;
    private long pcStationId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BookingStatus status;
    private BigDecimal estimatedAmount;

    public Booking() {
    }

    public Booking(long id, long customerId, long pcStationId, LocalDateTime startTime, LocalDateTime endTime, BookingStatus status, BigDecimal estimatedAmount) {
        this.id = id;
        this.customerId = customerId;
        this.pcStationId = pcStationId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.estimatedAmount = estimatedAmount;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getPcStationId() {
        return pcStationId;
    }

    public void setPcStationId(long pcStationId) {
        this.pcStationId = pcStationId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BigDecimal getEstimatedAmount() {
        return estimatedAmount;
    }

    public void setEstimatedAmount(BigDecimal estimatedAmount) {
        this.estimatedAmount = estimatedAmount;
    }
}
