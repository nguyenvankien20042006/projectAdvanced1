package com.cyber.dao.jdbc;

import com.cyber.dao.FoodOrderDao;
import com.cyber.model.FoodOrder;
import com.cyber.model.OrderItem;
import com.cyber.model.enums.OrderStatus;
import com.cyber.util.ConnectionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcFoodOrderDao implements FoodOrderDao {
    @Override
    public FoodOrder createOrder(FoodOrder order, List<OrderItem> items) throws SQLException {
        String orderSql = "INSERT INTO food_orders(booking_id, customer_id, status, total_amount, created_at) VALUES (?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items(order_id, menu_item_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        try (var connection = ConnectionManager.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement orderStatement = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    orderStatement.setLong(1, order.getBookingId());
                    orderStatement.setLong(2, order.getCustomerId());
                    orderStatement.setString(3, order.getStatus().name());
                    orderStatement.setBigDecimal(4, order.getTotalAmount());
                    orderStatement.setTimestamp(5, Timestamp.valueOf(order.getCreatedAt()));
                    orderStatement.executeUpdate();
                    try (ResultSet generatedKeys = orderStatement.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            order.setId(generatedKeys.getLong(1));
                        }
                    }
                }

                try (PreparedStatement itemStatement = connection.prepareStatement(itemSql)) {
                    for (OrderItem item : items) {
                        itemStatement.setLong(1, order.getId());
                        itemStatement.setLong(2, item.getMenuItemId());
                        itemStatement.setInt(3, item.getQuantity());
                        itemStatement.setBigDecimal(4, item.getUnitPrice());
                        itemStatement.addBatch();
                    }
                    itemStatement.executeBatch();
                }

                connection.commit();
                return order;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<FoodOrder> findAll() throws SQLException {
        String sql = "SELECT * FROM food_orders ORDER BY created_at DESC";
        List<FoodOrder> orders = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                orders.add(mapRow(resultSet));
            }
        }
        return orders;
    }

    @Override
    public List<FoodOrder> findByCustomerId(long customerId) throws SQLException {
        String sql = "SELECT * FROM food_orders WHERE customer_id = ? ORDER BY created_at DESC";
        List<FoodOrder> orders = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(mapRow(resultSet));
                }
            }
        }
        return orders;
    }

    @Override
    public Optional<FoodOrder> findById(long orderId) throws SQLException {
        String sql = "SELECT * FROM food_orders WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public void updateStatus(long orderId, OrderStatus status) throws SQLException {
        String sql = "UPDATE food_orders SET status = ? WHERE id = ?";
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setLong(2, orderId);
            statement.executeUpdate();
        }
    }

    private FoodOrder mapRow(ResultSet resultSet) throws SQLException {
        return new FoodOrder(
                resultSet.getLong("id"),
                resultSet.getLong("booking_id"),
                resultSet.getLong("customer_id"),
                OrderStatus.valueOf(resultSet.getString("status")),
                resultSet.getBigDecimal("total_amount"),
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
