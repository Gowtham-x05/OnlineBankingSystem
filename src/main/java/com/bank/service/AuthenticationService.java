package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.UserDAO;
import com.bank.database.DBConnection;
import com.bank.model.Account;
import com.bank.model.Role;
import com.bank.model.User;
import com.bank.util.AccountNumberGenerator;
import com.bank.util.PasswordUtil;
import com.bank.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Service class handling user registration and authentication logic.
 */
public class AuthenticationService {

    private final UserDAO userDAO;
    private final AccountDAO accountDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
        this.accountDAO = new AccountDAO();
    }

    /**
     * Registers a new customer user and creates an initial bank account atomically.
     * 
     * @return Created User object
     * @throws IllegalArgumentException if input validation fails
     * @throws SQLException if database operation fails
     */
    public User registerCustomer(String fullName, String email, String phone, String address,
                                 String username, String rawPassword, String accountType,
                                 double initialDeposit) throws SQLException {

        // 1. Input Validation
        if (!ValidationUtil.isValidName(fullName)) {
            throw new IllegalArgumentException("Invalid full name. Name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format (e.g., user@domain.com).");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid phone number. Must be 10-15 digits.");
        }
        if (!ValidationUtil.isValidUsername(username)) {
            throw new IllegalArgumentException("Invalid username. Use 3-20 alphanumeric characters or underscores.");
        }
        if (!ValidationUtil.isValidPassword(rawPassword)) {
            throw new IllegalArgumentException("Password does not satisfy security policy!\n" +
                    "(Min 8 characters, at least 1 uppercase, 1 lowercase, 1 digit, and 1 special char)");
        }
        if (!ValidationUtil.isValidAmount(initialDeposit)) {
            throw new IllegalArgumentException("Initial deposit amount must be greater than $0.00.");
        }

        // 2. Uniqueness Check
        if (userDAO.isUsernameOrEmailExists(username, email)) {
            throw new IllegalArgumentException("Username or Email already registered in system.");
        }

        // 3. Password Hashing
        String passwordHash = PasswordUtil.hashPassword(rawPassword);

        User newUser = new User(fullName, email, phone, address, username, passwordHash, Role.CUSTOMER, "ACTIVE");

        // 4. Atomic Database Transaction
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Insert User
                int userId = userDAO.createUser(newUser, conn);

                // Generate Unique Account Number
                String accountNumber = AccountNumberGenerator.generateAccountNumber();
                Account newAccount = new Account(accountNumber, userId, initialDeposit, accountType.toUpperCase());

                // Insert Account
                accountDAO.createAccount(newAccount, conn);

                // Commit Transaction
                conn.commit();
                return newUser;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Authenticates customer credentials.
     * 
     * @return User object if successful
     * @throws IllegalArgumentException if invalid credentials or unauthorized role
     */
    public User authenticateUser(String username, String rawPassword) throws SQLException {
        if (username == null || rawPassword == null) {
            throw new IllegalArgumentException("Username and Password are required.");
        }

        User user = userDAO.getUserByUsername(username.trim());
        if (user == null) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        if (!PasswordUtil.verifyPassword(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("Account is inactive or suspended. Please contact admin.");
        }

        return user;
    }

    /**
     * Authenticates admin credentials from admins table or users table.
     */
    public boolean authenticateAdmin(String username, String rawPassword) throws SQLException {
        if (username == null || rawPassword == null) {
            return false;
        }

        String sql = "SELECT password_hash FROM admins WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    return PasswordUtil.verifyPassword(rawPassword, storedHash);
                }
            }
        }
        return false;
    }
}
