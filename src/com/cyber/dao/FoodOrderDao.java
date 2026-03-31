package com.cyber.dao;

import com.cyber.model.FoodOrder;
import com.cyber.model.OrderItem;
import com.cyber.model.enums.OrderStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface FoodOrderDao {
    FoodOrder createOrder(FoodOrder order, List<OrderItem> items) throws SQLException;

    List<FoodOrder> findAll() throws SQLException;

    List<FoodOrder> findByCustomerId(long customerId) throws SQLException;

    Optional<FoodOrder> findById(long orderId) throws SQLException;

    void updateStatus(long orderId, OrderStatus status) throws SQLException;
}
