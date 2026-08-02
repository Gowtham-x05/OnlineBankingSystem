/**
 * Administrator Control Panel Service Module
 */
import { DBStore } from './data.js';

export class AdminService {

  static getAllCustomersWithAccounts() {
    const users = DBStore.getUsers().filter(u => u.role === 'CUSTOMER');
    const accounts = DBStore.getAccounts();

    return users.map(user => {
      const account = accounts.find(a => a.userId === user.userId);
      return {
        ...user,
        accountNumber: account ? account.accountNumber : 'N/A',
        balance: account ? account.balance : 0.00,
        accountType: account ? account.accountType : 'N/A'
      };
    });
  }

  static searchCustomers(keyword) {
    const all = this.getAllCustomersWithAccounts();
    if (!keyword || !keyword.trim()) return all;
    
    const query = keyword.toLowerCase().trim();
    return all.filter(c => 
      c.fullName.toLowerCase().includes(query) ||
      c.username.toLowerCase().includes(query) ||
      c.email.toLowerCase().includes(query) ||
      c.accountNumber.includes(query)
    );
  }

  static deleteCustomer(userId) {
    let users = DBStore.getUsers();
    let accounts = DBStore.getAccounts();

    const targetUser = users.find(u => u.userId === userId);
    if (!targetUser) throw new Error("Customer not found.");
    if (targetUser.role === 'ADMIN') throw new Error("Cannot delete Administrator account!");

    users = users.filter(u => u.userId !== userId);
    accounts = accounts.filter(a => a.userId !== userId);

    DBStore.saveUsers(users);
    DBStore.saveAccounts(accounts);
    return true;
  }

  static getTotalVaultBalance() {
    const accounts = DBStore.getAccounts();
    return accounts.reduce((sum, a) => sum + (a.balance || 0), 0);
  }

  static getAllSystemTransactions() {
    const transactions = DBStore.getTransactions();
    const accounts = DBStore.getAccounts();

    return transactions
      .map(tx => {
        const senderAcc = accounts.find(a => a.accountId === tx.senderAccountId);
        const receiverAcc = accounts.find(a => a.accountId === tx.receiverAccountId);

        return {
          ...tx,
          senderNumber: senderAcc ? senderAcc.accountNumber : 'External / System',
          receiverNumber: receiverAcc ? receiverAcc.accountNumber : 'External / Cash'
        };
      })
      .sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
  }
}
