package com.cyber.model;

import com.cyber.model.enums.AreaType;
import com.cyber.model.enums.PcStatus;

import java.math.BigDecimal;

public class PcStation {
    private long id;
    private String stationCode;
    private AreaType areaType;
    private String configuration;
    private BigDecimal hourlyRate;
    private PcStatus status;

    public PcStation() {
    }

    public PcStation(long id, String stationCode, AreaType areaType, String configuration, BigDecimal hourlyRate, PcStatus status) {
        this.id = id;
        this.stationCode = stationCode;
        this.areaType = areaType;
        this.configuration = configuration;
        this.hourlyRate = hourlyRate;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getStationCode() {
        return stationCode;
    }

    public void setStationCode(String stationCode) {
        this.stationCode = stationCode;
    }

    public AreaType getAreaType() {
        return areaType;
    }

    public void setAreaType(AreaType areaType) {
        this.areaType = areaType;
    }

    public String getConfiguration() {
        return configuration;
    }

    public void setConfiguration(String configuration) {
        this.configuration = configuration;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public PcStatus getStatus() {
        return status;
    }

    public void setStatus(PcStatus status) {
        this.status = status;
    }
}
