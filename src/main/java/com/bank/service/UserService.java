package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.database.DBConnection;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.model.User;
import com.bank.util.PasswordUtil;
import com.bank.util.ValidationUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/**
 * Service class handling all Customer Banking operations.
 */
public class UserService {

    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public UserService() {
        this.userDAO = new UserDAO();
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public User getProfile(int userId) throws SQLException {
        return userDAO.getUserById(userId);
    }

    public boolean updateProfile(User user) throws SQLException {
        if (!ValidationUtil.isValidName(user.getFullName())) {
            throw new IllegalArgumentException("Invalid full name.");
        }
        if (!ValidationUtil.isValidEmail(user.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (!ValidationUtil.isValidPhone(user.getPhone())) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        return userDAO.updateProfile(user);
    }

    public Account getAccountDetails(int userId) throws SQLException {
        return accountDAO.getAccountByUserId(userId);
    }

    public double checkBalance(int userId) throws SQLException {
        Account account = accountDAO.getAccountByUserId(userId);
        if (account == null) {
            throw new IllegalStateException("Bank account not found for user ID: " + userId);
        }
        return account.getBalance();
    }

    /**
     * Deposits money into customer account using atomic JDBC transaction.
     */
    public boolean deposit(int userId, double amount) throws SQLException {
        if (!ValidationUtil.isValidAmount(amount)) {
            throw new IllegalArgumentException("Deposit amount must be positive and greater than $0.00.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account account = accountDAO.getAccountByUserId(userId);
                if (account == null) {
                    throw new IllegalStateException("Account not found.");
                }

                double newBalance = account.getBalance() + amount;
                accountDAO.updateBalance(account.getAccountId(), newBalance, conn);

                String txRef = "DEP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                Transaction tx = new Transaction(txRef, null, account.getAccountId(),
                        TransactionType.DEPOSIT, amount, "Cash Deposit");
                
                transactionDAO.logTransaction(tx, conn);

                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Withdraws money from customer account with balance check and transaction rollback.
     */
    public boolean withdraw(int userId, double amount) throws SQLException {
        if (!ValidationUtil.isValidAmount(amount)) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account account = accountDAO.getAccountByUserId(userId);
                if (account == null) {
                    throw new IllegalStateException("Account not found.");
                }

                if (account.getBalance() < amount) {
                    throw new IllegalArgumentException(String.format("Insufficient funds! Current Balance: $%.2f, Requested: $%.2f",
                            account.getBalance(), amount));
                }

                double newBalance = account.getBalance() - amount;
                accountDAO.updateBalance(account.getAccountId(), newBalance, conn);

                String txRef = "WTH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                Transaction tx = new Transaction(txRef, account.getAccountId(), null,
                        TransactionType.WITHDRAWAL, amount, "Cash Withdrawal");
                
                transactionDAO.logTransaction(tx, conn);

                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Transfers money between two accounts atomically with JDBC transaction management.
     */
    public boolean transferMoney(int senderUserId, String targetAccountNumber, double amount, String description) throws SQLException {
        if (!ValidationUtil.isValidAmount(amount)) {
            throw new IllegalArgumentException("Transfer amount must be positive and greater than $0.00.");
        }
        if (!ValidationUtil.isValidAccountNumber(targetAccountNumber)) {
            throw new IllegalArgumentException("Target account number must be a valid 12-digit string.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account senderAccount = accountDAO.getAccountByUserId(senderUserId);
                if (senderAccount == null) {
                    throw new IllegalStateException("Sender bank account not found.");
                }

                if (senderAccount.getAccountNumber().equalsIgnoreCase(targetAccountNumber.trim())) {
                    throw new IllegalArgumentException("Sender and Receiver accounts cannot be the same!");
                }

                Account receiverAccount = accountDAO.getAccountByNumber(targetAccountNumber.trim(), conn);
                if (receiverAccount == null) {
                    throw new IllegalArgumentException("Target account number (" + targetAccountNumber + ") does not exist.");
                }

                if (senderAccount.getBalance() < amount) {
                    throw new IllegalArgumentException(String.format("Insufficient balance! Available: $%.2f, Requested Transfer: $%.2f",
                            senderAccount.getBalance(), amount));
                }

                // Debit sender & Credit receiver
                accountDAO.updateBalance(senderAccount.getAccountId(), senderAccount.getBalance() - amount, conn);
                accountDAO.updateBalance(receiverAccount.getAccountId(), receiverAccount.getBalance() + amount, conn);

                // Audit Log
                String txRef = "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                String note = (description == null || description.trim().isEmpty()) ? "Fund Transfer" : description.trim();
                
                Transaction tx = new Transaction(txRef, senderAccount.getAccountId(), receiverAccount.getAccountId(),
                        TransactionType.TRANSFER, amount, note);
                
                transactionDAO.logTransaction(tx, conn);

                // Commit Transaction
                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Transaction> getTransactionHistory(int userId) throws SQLException {
        Account account = accountDAO.getAccountByUserId(userId);
        if (account == null) {
            throw new IllegalStateException("Account not found.");
        }
        return transactionDAO.getTransactionsByAccountId(account.getAccountId());
    }

    public boolean changePassword(int userId, String oldRawPassword, String newRawPassword) throws SQLException {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            throw new IllegalStateException("User not found.");
        }

        if (!PasswordUtil.verifyPassword(oldRawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Incorrect existing password.");
        }

        if (!ValidationUtil.isValidPassword(newRawPassword)) {
            throw new IllegalArgumentException("New password does not meet security criteria!");
        }

        String newHash = PasswordUtil.hashPassword(newRawPassword);
        return userDAO.updatePassword(userId, newHash);
    }
}
