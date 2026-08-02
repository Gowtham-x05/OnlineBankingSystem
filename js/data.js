/**
 * Apex Global Bank - Persistent LocalStorage Database Engine
 */

const STORAGE_KEYS = {
  USERS: 'apex_bank_users',
  ACCOUNTS: 'apex_bank_accounts',
  TRANSACTIONS: 'apex_bank_transactions',
  ADMINS: 'apex_bank_admins',
  SESSION: 'apex_bank_session'
};

// Seed Data
const INITIAL_ADMINS = [
  {
    adminId: 1,
    username: 'admin',
    passwordHash: '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', // Admin@123
    fullName: 'System Administrator',
    email: 'admin@onlinebank.com',
    createdAt: new Date().toISOString()
  }
];

const INITIAL_USERS = [
  {
    userId: 1,
    fullName: 'John Doe',
    email: 'john.doe@example.com',
    phone: '9876543210',
    address: '123 Main Street, New York, NY',
    username: 'john_doe',
    passwordHash: '53a7fd96e2e01b7a242ec46487e411b058a5e82f5b82e2195f27572d4cf605d3', // User@123
    role: 'CUSTOMER',
    status: 'ACTIVE',
    createdAt: new Date().toISOString()
  },
  {
    userId: 2,
    fullName: 'Jane Smith',
    email: 'jane.smith@example.com',
    phone: '9123456789',
    address: '456 Oak Avenue, Boston, MA',
    username: 'jane_smith',
    passwordHash: '53a7fd96e2e01b7a242ec46487e411b058a5e82f5b82e2195f27572d4cf605d3', // User@123
    role: 'CUSTOMER',
    status: 'ACTIVE',
    createdAt: new Date().toISOString()
  }
];

const INITIAL_ACCOUNTS = [
  {
    accountId: 1,
    accountNumber: '100000000001',
    userId: 1,
    balance: 5000.00,
    accountType: 'SAVINGS',
    createdAt: new Date().toISOString()
  },
  {
    accountId: 2,
    accountNumber: '100000000002',
    userId: 2,
    balance: 2500.00,
    accountType: 'CHECKING',
    createdAt: new Date().toISOString()
  }
];

const INITIAL_TRANSACTIONS = [
  {
    transactionId: 1,
    transactionRef: 'DEP-SEED-001',
    senderAccountId: null,
    receiverAccountId: 1,
    transactionType: 'DEPOSIT',
    amount: 5000.00,
    description: 'Initial Account Seed Deposit',
    timestamp: new Date(Date.now() - 86400000 * 2).toISOString()
  },
  {
    transactionId: 2,
    transactionRef: 'DEP-SEED-002',
    senderAccountId: null,
    receiverAccountId: 2,
    transactionType: 'DEPOSIT',
    amount: 2500.00,
    description: 'Initial Account Seed Deposit',
    timestamp: new Date(Date.now() - 86400000).toISOString()
  }
];

export class DBStore {
  static init() {
    if (!localStorage.getItem(STORAGE_KEYS.ADMINS)) {
      localStorage.setItem(STORAGE_KEYS.ADMINS, JSON.stringify(INITIAL_ADMINS));
    }
    if (!localStorage.getItem(STORAGE_KEYS.USERS)) {
      localStorage.setItem(STORAGE_KEYS.USERS, JSON.stringify(INITIAL_USERS));
    }
    if (!localStorage.getItem(STORAGE_KEYS.ACCOUNTS)) {
      localStorage.setItem(STORAGE_KEYS.ACCOUNTS, JSON.stringify(INITIAL_ACCOUNTS));
    }
    if (!localStorage.getItem(STORAGE_KEYS.TRANSACTIONS)) {
      localStorage.setItem(STORAGE_KEYS.TRANSACTIONS, JSON.stringify(INITIAL_TRANSACTIONS));
    }
  }

  static getUsers() {
    return JSON.parse(localStorage.getItem(STORAGE_KEYS.USERS) || '[]');
  }

  static saveUsers(users) {
    localStorage.setItem(STORAGE_KEYS.USERS, JSON.stringify(users));
  }

  static getAccounts() {
    return JSON.parse(localStorage.getItem(STORAGE_KEYS.ACCOUNTS) || '[]');
  }

  static saveAccounts(accounts) {
    localStorage.setItem(STORAGE_KEYS.ACCOUNTS, JSON.stringify(accounts));
  }

  static getTransactions() {
    return JSON.parse(localStorage.getItem(STORAGE_KEYS.TRANSACTIONS) || '[]');
  }

  static saveTransactions(txs) {
    localStorage.setItem(STORAGE_KEYS.TRANSACTIONS, JSON.stringify(txs));
  }

  static getAdmins() {
    return JSON.parse(localStorage.getItem(STORAGE_KEYS.ADMINS) || '[]');
  }

  static getSession() {
    return JSON.parse(localStorage.getItem(STORAGE_KEYS.SESSION) || 'null');
  }

  static setSession(user) {
    localStorage.setItem(STORAGE_KEYS.SESSION, JSON.stringify(user));
  }

  static clearSession() {
    localStorage.removeItem(STORAGE_KEYS.SESSION);
  }
}
