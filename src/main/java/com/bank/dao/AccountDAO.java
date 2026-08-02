package com.bank.dao;

import com.bank.database.DBConnection;
import com.bank.model.Account;

import java.sql.*;

/**
 * Data Access Object (DAO) for Account operations using PreparedStatements.
 */
public class AccountDAO {

    /**
     * Inserts a new bank account for a customer within an active Connection transaction context.
     */
    public int createAccount(Account account, Connection conn) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, user_id, balance, account_type) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, account.getAccountNumber());
            pstmt.setInt(2, account.getUserId());
            pstmt.setDouble(3, account.getBalance());
            pstmt.setString(4, account.getAccountType());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating account failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    account.setAccountId(id);
                    return id;
                } else {
                    throw new SQLException("Creating account failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Retrieves account by user ID.
     */
    public Account getAccountByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    /**
     * Retrieves account by account_number.
     */
    public Account getAccountByNumber(String accountNumber) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    /**
     * Retrieves account by account_number within an active Transaction Connection.
     */
    public Account getAccountByNumber(String accountNumber, Connection conn) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_number = ? FOR UPDATE";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    /**
     * Retrieves account by account_id within an active Transaction Connection with FOR UPDATE pessimistic locking.
     */
    public Account getAccountById(int accountId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id = ? FOR UPDATE";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    /**
     * Updates account balance within an existing transactional Connection.
     */
    public boolean updateBalance(int accountId, double newBalance, Connection conn) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newBalance);
            pstmt.setInt(2, accountId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Updates account balance with auto-commit connection.
     */
    public boolean updateBalance(int accountId, double newBalance) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return updateBalance(accountId, newBalance, conn);
        }
    }

    /**
     * Aggregates total balance across all bank accounts (for Admin overview).
     */
    public double getTotalBankBalance() throws SQLException {
        String sql = "SELECT SUM(balance) FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.00;
    }

    private Account mapResultSetToAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setUserId(rs.getInt("user_id"));
        account.setBalance(rs.getDouble("balance"));
        account.setAccountType(rs.getString("account_type"));
        account.setCreatedAt(rs.getTimestamp("created_at"));
        return account;
    }
}
