package com.bank.model;

import java.sql.Timestamp;

/**
 * Domain model representing a Customer Bank Account.
 */
public class Account {
    private int accountId;
    private String accountNumber;
    private int userId;
    private double balance;
    private String accountType; // e.g., "SAVINGS", "CHECKING"
    private Timestamp createdAt;

    public Account() {
    }

    public Account(int accountId, String accountNumber, int userId, double balance, String accountType, Timestamp createdAt) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.balance = balance;
        this.accountType = accountType;
        this.createdAt = createdAt;
    }

    public Account(String accountNumber, int userId, double balance, String accountType) {
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.balance = balance;
        this.accountType = accountType;
    }

    // Getters and Setters
    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Account [ID=%d, AccountNo='%s', UserID=%d, Balance=$%.2f, Type='%s']",
                accountId, accountNumber, userId, balance, accountType);
    }
}
