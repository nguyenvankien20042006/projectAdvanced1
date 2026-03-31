package com.cyber.dao;

import com.cyber.model.PcStation;
import com.cyber.model.enums.AreaType;
import com.cyber.model.enums.PcStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PcStationDao {
    PcStation create(PcStation pcStation) throws SQLException;

    List<PcStation> findAll() throws SQLException;

    List<PcStation> findAvailableByArea(AreaType areaType) throws SQLException;

    Optional<PcStation> findById(long id) throws SQLException;

    void update(PcStation pcStation) throws SQLException;

    void updateStatus(long id, PcStatus status) throws SQLException;

    void delete(long id) throws SQLException;
}
