package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Transaction;
import com.bank.model.User;

import java.sql.SQLException;
import java.util.List;

/**
 * Service class handling Administrative operations.
 */
public class AdminService {

    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public AdminService() {
        this.userDAO = new UserDAO();
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public List<User> getAllCustomers() throws SQLException {
        return userDAO.getAllCustomers();
    }

    public List<User> searchCustomers(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCustomers();
        }
        return userDAO.searchCustomers(keyword.trim());
    }

    public boolean deleteCustomer(int userId) throws SQLException {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("Customer ID " + userId + " does not exist.");
        }
        if ("ADMIN".equalsIgnoreCase(user.getRole().name())) {
            throw new IllegalArgumentException("Cannot delete Administrator account!");
        }
        return userDAO.deleteUser(userId);
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        return transactionDAO.getAllTransactions();
    }

    public double getTotalBankBalance() throws SQLException {
        return accountDAO.getTotalBankBalance();
    }
}
