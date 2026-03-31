package com.cyber.dao.jdbc;

import com.cyber.dao.MenuItemDao;
import com.cyber.model.MenuItem;
import com.cyber.util.ConnectionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcMenuItemDao implements MenuItemDao {
    @Override
    public MenuItem create(MenuItem menuItem) throws SQLException {
        String sql = "INSERT INTO menu_items(item_name, description, price, stock_quantity, is_active) VALUES (?, ?, ?, ?, ?)";
        try (var connection = ConnectionManager.getConnection();
             var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, menuItem.getItemName());
            statement.setString(2, menuItem.getDescription());
            statement.setBigDecimal(3, menuItem.getPrice());
            statement.setInt(4, menuItem.getStockQuantity());
            statement.setBoolean(5, menuItem.isActive());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    menuItem.setId(generatedKeys.getLong(1));
                }
            }
            return menuItem;
        }
    }

    @Override
    public List<MenuItem> findAll() throws SQLException {
        String sql = "SELECT * FROM menu_items ORDER BY id";
        List<MenuItem> menuItems = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                menuItems.add(mapRow(resultSet));
            }
        }
        return menuItems;
    }

    @Override
    public List<MenuItem> findAllActive() throws SQLException {
        String sql = "SELECT * FROM menu_items WHERE is_active = TRUE ORDER BY id";
        List<MenuItem> menuItems = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                menuItems.add(mapRow(resultSet));
            }
        }
        return menuItems;
    }

    @Override
    public Optional<MenuItem> findById(long id) throws SQLException {
        String sql = "SELECT * FROM menu_items WHERE id = ?";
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
    public void update(MenuItem menuItem) throws SQLException {
        String sql = "UPDATE menu_items SET item_name = ?, description = ?, price = ?, stock_quantity = ?, is_active = ? WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, menuItem.getItemName());
            statement.setString(2, menuItem.getDescription());
            statement.setBigDecimal(3, menuItem.getPrice());
            statement.setInt(4, menuItem.getStockQuantity());
            statement.setBoolean(5, menuItem.isActive());
            statement.setLong(6, menuItem.getId());
            statement.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        String sql = "UPDATE menu_items SET is_active = FALSE WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    @Override
    public void updateStock(long id, int newStock) throws SQLException {
        String sql = "UPDATE menu_items SET stock_quantity = ? WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newStock);
            statement.setLong(2, id);
            statement.executeUpdate();
        }
    }

    private MenuItem mapRow(ResultSet resultSet) throws SQLException {
        return new MenuItem(
                resultSet.getLong("id"),
                resultSet.getString("item_name"),
                resultSet.getString("description"),
                resultSet.getBigDecimal("price"),
                resultSet.getInt("stock_quantity"),
                resultSet.getBoolean("is_active")
        );
    }
}
