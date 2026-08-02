/**
 * Core Banking Operations Module (Deposit, Withdraw, Transfer, History)
 */
import { DBStore } from './data.js';

export class BankingService {

  static getAccountByUserId(userId) {
    const accounts = DBStore.getAccounts();
    return accounts.find(a => a.userId === userId) || null;
  }

  static getAccountByNumber(accountNumber) {
    const accounts = DBStore.getAccounts();
    return accounts.find(a => a.accountNumber.trim() === accountNumber.trim()) || null;
  }

  static deposit(userId, amount) {
    const parsedAmount = parseFloat(amount);
    if (isNaN(parsedAmount) || parsedAmount <= 0) {
      throw new Error("Deposit amount must be positive and greater than $0.00.");
    }

    const accounts = DBStore.getAccounts();
    const accountIndex = accounts.findIndex(a => a.userId === userId);
    if (accountIndex === -1) throw new Error("Account not found for user.");

    accounts[accountIndex].balance += parsedAmount;

    // Log Transaction
    const transactions = DBStore.getTransactions();
    const txId = transactions.length > 0 ? Math.max(...transactions.map(t => t.transactionId)) + 1 : 1;
    const txRef = 'DEP-' + Math.random().toString(36).substring(2, 9).toUpperCase();

    const newTx = {
      transactionId: txId,
      transactionRef: txRef,
      senderAccountId: null,
      receiverAccountId: accounts[accountIndex].accountId,
      transactionType: 'DEPOSIT',
      amount: parsedAmount,
      description: 'Cash Deposit via Portal',
      timestamp: new Date().toISOString()
    };

    transactions.push(newTx);
    DBStore.saveAccounts(accounts);
    DBStore.saveTransactions(transactions);

    return accounts[accountIndex];
  }

  static withdraw(userId, amount) {
    const parsedAmount = parseFloat(amount);
    if (isNaN(parsedAmount) || parsedAmount <= 0) {
      throw new Error("Withdrawal amount must be positive and greater than $0.00.");
    }

    const accounts = DBStore.getAccounts();
    const accountIndex = accounts.findIndex(a => a.userId === userId);
    if (accountIndex === -1) throw new Error("Account not found for user.");

    if (accounts[accountIndex].balance < parsedAmount) {
      throw new Error(`Insufficient funds! Available balance: $${accounts[accountIndex].balance.toFixed(2)}`);
    }

    accounts[accountIndex].balance -= parsedAmount;

    // Log Transaction
    const transactions = DBStore.getTransactions();
    const txId = transactions.length > 0 ? Math.max(...transactions.map(t => t.transactionId)) + 1 : 1;
    const txRef = 'WTH-' + Math.random().toString(36).substring(2, 9).toUpperCase();

    const newTx = {
      transactionId: txId,
      transactionRef: txRef,
      senderAccountId: accounts[accountIndex].accountId,
      receiverAccountId: null,
      transactionType: 'WITHDRAWAL',
      amount: parsedAmount,
      description: 'Cash Withdrawal via Portal',
      timestamp: new Date().toISOString()
    };

    transactions.push(newTx);
    DBStore.saveAccounts(accounts);
    DBStore.saveTransactions(transactions);

    return accounts[accountIndex];
  }

  static transferMoney(senderUserId, targetAccountNumber, amount, description) {
    const parsedAmount = parseFloat(amount);
    if (isNaN(parsedAmount) || parsedAmount <= 0) {
      throw new Error("Transfer amount must be greater than $0.00.");
    }

    const targetNum = targetAccountNumber ? targetAccountNumber.trim() : '';
    if (!/^[0-9]{12}$/.test(targetNum)) {
      throw new Error("Target account number must be a valid 12-digit number.");
    }

    const accounts = DBStore.getAccounts();
    const senderIdx = accounts.findIndex(a => a.userId === senderUserId);
    if (senderIdx === -1) throw new Error("Sender account not found.");

    if (accounts[senderIdx].accountNumber === targetNum) {
      throw new Error("Sender and Receiver accounts cannot be the same!");
    }

    const receiverIdx = accounts.findIndex(a => a.accountNumber === targetNum);
    if (receiverIdx === -1) {
      throw new Error(`Target account number (${targetNum}) does not exist in bank database.`);
    }

    if (accounts[senderIdx].balance < parsedAmount) {
      throw new Error(`Insufficient balance! Available: $${accounts[senderIdx].balance.toFixed(2)}, Requested Transfer: $${parsedAmount.toFixed(2)}`);
    }

    // Atomic debit/credit
    accounts[senderIdx].balance -= parsedAmount;
    accounts[receiverIdx].balance += parsedAmount;

    // Log Transaction
    const transactions = DBStore.getTransactions();
    const txId = transactions.length > 0 ? Math.max(...transactions.map(t => t.transactionId)) + 1 : 1;
    const txRef = 'TRF-' + Math.random().toString(36).substring(2, 9).toUpperCase();

    const newTx = {
      transactionId: txId,
      transactionRef: txRef,
      senderAccountId: accounts[senderIdx].accountId,
      receiverAccountId: accounts[receiverIdx].accountId,
      transactionType: 'TRANSFER',
      amount: parsedAmount,
      description: description && description.trim() ? description.trim() : 'Fund Transfer',
      timestamp: new Date().toISOString()
    };

    transactions.push(newTx);
    DBStore.saveAccounts(accounts);
    DBStore.saveTransactions(transactions);

    return {
      txRef,
      senderAccount: accounts[senderIdx],
      receiverAccount: accounts[receiverIdx],
      amount: parsedAmount,
      timestamp: newTx.timestamp
    };
  }

  static getTransactionsForUser(userId) {
    const account = this.getAccountByUserId(userId);
    if (!account) return [];

    const transactions = DBStore.getTransactions();
    return transactions
      .filter(t => t.senderAccountId === account.accountId || t.receiverAccountId === account.accountId)
      .sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
  }

  static updateUserProfile(userId, { fullName, email, phone, address }) {
    const users = DBStore.getUsers();
    const index = users.findIndex(u => u.userId === userId);
    if (index === -1) throw new Error("User not found.");

    users[index].fullName = fullName.trim();
    users[index].email = email.trim();
    users[index].phone = phone.trim();
    users[index].address = address.trim();

    DBStore.saveUsers(users);
    
    // Update session
    const currentSession = DBStore.getSession();
    if (currentSession && currentSession.userId === userId) {
      DBStore.setSession(users[index]);
    }

    return users[index];
  }
}
