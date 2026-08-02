package com.bank.model;

import java.sql.Timestamp;

/**
 * Domain model representing a User in the Online Banking System.
 */
public class User {
    private int userId;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String username;
    private String passwordHash;
    private Role role;
    private String status;
    private Timestamp createdAt;

    public User() {
    }

    public User(int userId, String fullName, String email, String phone, String address, 
                String username, String passwordHash, Role role, String status, Timestamp createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    public User(String fullName, String email, String phone, String address, 
                String username, String passwordHash, Role role, String status) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("User [ID=%d, Name='%s', Email='%s', Phone='%s', Username='%s', Role=%s, Status='%s']",
                userId, fullName, email, phone, username, role, status);
    }
}
