package com.cyber.dao.jdbc;

import com.cyber.dao.TransactionHistoryDao;
import com.cyber.model.TransactionHistory;
import com.cyber.model.enums.TransactionType;
import com.cyber.util.ConnectionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class JdbcTransactionHistoryDao implements TransactionHistoryDao {
    @Override
    public TransactionHistory create(TransactionHistory transactionHistory) throws SQLException {
        String sql = """
                INSERT INTO transactions(user_id, transaction_type, amount, balance_before, balance_after, description, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (var connection = ConnectionManager.getConnection();
             var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, transactionHistory.getUserId());
            statement.setString(2, transactionHistory.getTransactionType().name());
            statement.setBigDecimal(3, transactionHistory.getAmount());
            statement.setBigDecimal(4, transactionHistory.getBalanceBefore());
            statement.setBigDecimal(5, transactionHistory.getBalanceAfter());
            statement.setString(6, transactionHistory.getDescription());
            statement.setTimestamp(7, Timestamp.valueOf(transactionHistory.getCreatedAt()));
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    transactionHistory.setId(generatedKeys.getLong(1));
                }
            }
            return transactionHistory;
        }
    }

    @Override
    public List<TransactionHistory> findByUserId(long userId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY created_at DESC, id DESC";
        List<TransactionHistory> histories = new ArrayList<>();
        try (var connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    histories.add(mapRow(resultSet));
                }
            }
        }
        return histories;
    }

    private TransactionHistory mapRow(ResultSet resultSet) throws SQLException {
        return new TransactionHistory(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                TransactionType.valueOf(resultSet.getString("transaction_type")),
                resultSet.getBigDecimal("amount"),
                resultSet.getBigDecimal("balance_before"),
                resultSet.getBigDecimal("balance_after"),
                resultSet.getString("description"),
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
