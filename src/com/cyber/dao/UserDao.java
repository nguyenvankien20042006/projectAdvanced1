package com.cyber.dao;

import com.cyber.model.User;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UserDao {
    User create(User user) throws SQLException;

    Optional<User> findByUsername(String username) throws SQLException;

    Optional<User> findById(long id) throws SQLException;

    List<User> findAll() throws SQLException;

    void updateProfile(User user) throws SQLException;

    void updateBalance(long userId, BigDecimal newBalance) throws SQLException;
}
