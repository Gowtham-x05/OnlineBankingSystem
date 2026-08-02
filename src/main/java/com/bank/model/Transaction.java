package com.bank.model;

import java.sql.Timestamp;

/**
 * Domain model representing a financial transaction log entry.
 */
public class Transaction {
    private int transactionId;
    private String transactionRef;
    private Integer senderAccountId;
    private Integer receiverAccountId;
    private TransactionType transactionType;
    private double amount;
    private String description;
    private Timestamp timestamp;

    public Transaction() {
    }

    public Transaction(int transactionId, String transactionRef, Integer senderAccountId, Integer receiverAccountId,
                       TransactionType transactionType, double amount, String description, Timestamp timestamp) {
        this.transactionId = transactionId;
        this.transactionRef = transactionRef;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
    }

    public Transaction(String transactionRef, Integer senderAccountId, Integer receiverAccountId,
                       TransactionType transactionType, double amount, String description) {
        this.transactionRef = transactionRef;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
    }

    // Getters and Setters
    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }

    public Integer getSenderAccountId() {
        return senderAccountId;
    }

    public void setSenderAccountId(Integer senderAccountId) {
        this.senderAccountId = senderAccountId;
    }

    public Integer getReceiverAccountId() {
        return receiverAccountId;
    }

    public void setReceiverAccountId(Integer receiverAccountId) {
        this.receiverAccountId = receiverAccountId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return String.format("Transaction [Ref='%s', Type=%s, Amount=$%.2f, SenderAcc=%s, ReceiverAcc=%s, Time=%s, Desc='%s']",
                transactionRef, transactionType, amount,
                senderAccountId == null ? "N/A" : senderAccountId,
                receiverAccountId == null ? "N/A" : receiverAccountId,
                timestamp, description);
    }
}
