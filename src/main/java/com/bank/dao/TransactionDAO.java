package com.bank.dao;

import com.bank.database.DBConnection;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Transaction audit logs.
 */
public class TransactionDAO {

    /**
     * Logs a transaction within an existing connection transaction context.
     */
    public boolean logTransaction(Transaction tx, Connection conn) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_ref, sender_account_id, receiver_account_id, " +
                     "transaction_type, amount, description) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, tx.getTransactionRef());
            
            if (tx.getSenderAccountId() != null) {
                pstmt.setInt(2, tx.getSenderAccountId());
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }

            if (tx.getReceiverAccountId() != null) {
                pstmt.setInt(3, tx.getReceiverAccountId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }

            pstmt.setString(4, tx.getTransactionType().name());
            pstmt.setDouble(5, tx.getAmount());
            pstmt.setString(6, tx.getDescription());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        tx.setTransactionId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Logs a transaction using a standalone auto-commit connection.
     */
    public boolean logTransaction(Transaction tx) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return logTransaction(tx, conn);
        }
    }

    /**
     * Retrieves transaction history for a given account_id.
     */
    public List<Transaction> getTransactionsByAccountId(int accountId) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE sender_account_id = ? OR receiver_account_id = ? " +
                     "ORDER BY timestamp DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, accountId);
            pstmt.setInt(2, accountId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTransaction(rs));
                }
            }
        }
        return list;
    }

    /**
     * Retrieves all system-wide transactions for Admin view.
     */
    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY timestamp DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                list.add(mapResultSetToTransaction(rs));
            }
        }
        return list;
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction();
        tx.setTransactionId(rs.getInt("transaction_id"));
        tx.setTransactionRef(rs.getString("transaction_ref"));
        
        int senderId = rs.getInt("sender_account_id");
        tx.setSenderAccountId(rs.wasNull() ? null : senderId);

        int receiverId = rs.getInt("receiver_account_id");
        tx.setReceiverAccountId(rs.wasNull() ? null : receiverId);

        tx.setTransactionType(TransactionType.valueOf(rs.getString("transaction_type")));
        tx.setAmount(rs.getDouble("amount"));
        tx.setDescription(rs.getString("description"));
        tx.setTimestamp(rs.getTimestamp("timestamp"));
        return tx;
    }
}
