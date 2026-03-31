package com.cyber.dao;

import com.cyber.model.MenuItem;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface MenuItemDao {
    MenuItem create(MenuItem menuItem) throws SQLException;

    List<MenuItem> findAll() throws SQLException;

    List<MenuItem> findAllActive() throws SQLException;

    Optional<MenuItem> findById(long id) throws SQLException;

    void update(MenuItem menuItem) throws SQLException;

    void delete(long id) throws SQLException;

    void updateStock(long id, int newStock) throws SQLException;
}
