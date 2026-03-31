package com.cyber.dao;

import com.cyber.model.TransactionHistory;

import java.sql.SQLException;
import java.util.List;

public interface TransactionHistoryDao {
    TransactionHistory create(TransactionHistory transactionHistory) throws SQLException;

    List<TransactionHistory> findByUserId(long userId) throws SQLException;
}
