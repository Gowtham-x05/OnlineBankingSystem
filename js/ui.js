/**
 * UI Renderer & DOM Event Controller
 */
import { DBStore } from './data.js';
import { BankingService } from './bank.js';
import { AdminService } from './admin.js';

export class UIRenderer {

  static showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    if (!container) return;

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    
    let icon = 'ℹ️';
    if (type === 'success') icon = '✅';
    if (type === 'error') icon = '❌';

    toast.innerHTML = `
      <span style="font-size: 1.2rem;">${icon}</span>
      <div style="flex: 1;">${message}</div>
    `;

    container.appendChild(toast);

    setTimeout(() => {
      toast.style.opacity = '0';
      toast.style.transform = 'translateX(100%)';
      setTimeout(() => toast.remove(), 300);
    }, 4000);
  }

  static switchView(viewName) {
    const views = ['landing-view', 'customer-dashboard', 'admin-dashboard'];
    views.forEach(v => {
      const el = document.getElementById(v);
      if (el) {
        if (v === viewName) {
          el.classList.remove('hidden');
        } else {
          el.classList.add('hidden');
        }
      }
    });

    // Update Nav Bar Actions
    const session = DBStore.getSession();
    const navUser = document.getElementById('nav-user-info');
    const navAuth = document.getElementById('nav-auth-actions');

    if (session) {
      if (navUser) {
        navUser.classList.remove('hidden');
        document.getElementById('nav-user-name').textContent = session.fullName;
        document.getElementById('nav-user-role').textContent = session.role;
      }
      if (navAuth) navAuth.classList.add('hidden');
    } else {
      if (navUser) navUser.classList.add('hidden');
      if (navAuth) navAuth.classList.remove('hidden');
    }
  }

  static renderCustomerDashboard(user) {
    const account = BankingService.getAccountByUserId(user.userId);
    if (!account) return;

    // Welcome Header
    document.getElementById('dash-user-name').textContent = user.fullName;
    document.getElementById('dash-user-id').textContent = user.userId;

    // Balance Card
    const balanceEl = document.getElementById('dash-account-balance');
    balanceEl.setAttribute('data-balance', account.balance.toFixed(2));
    balanceEl.textContent = `$${account.balance.toLocaleString('en-US', { minimumFractionDigits: 2 })}`;

    // Account Number
    document.getElementById('dash-account-number').textContent = account.accountNumber;
    document.getElementById('dash-account-type').textContent = account.accountType + ' ACCOUNT';

    // Compute Income & Expense Stats
    const txs = BankingService.getTransactionsForUser(user.userId);
    const deposits = txs
      .filter(t => t.receiverAccountId === account.accountId)
      .reduce((sum, t) => sum + t.amount, 0);

    const withdrawals = txs
      .filter(t => t.senderAccountId === account.accountId)
      .reduce((sum, t) => sum + t.amount, 0);

    document.getElementById('dash-total-deposits').textContent = `$${deposits.toLocaleString('en-US', { minimumFractionDigits: 2 })}`;
    document.getElementById('dash-total-withdrawals').textContent = `$${withdrawals.toLocaleString('en-US', { minimumFractionDigits: 2 })}`;

    // Render Transaction History
    this.renderTransactionTable(txs, account.accountId);
  }

  static renderTransactionTable(transactions, accountId) {
    const tbody = document.getElementById('tx-history-tbody');
    if (!tbody) return;

    if (transactions.length === 0) {
      tbody.innerHTML = `
        <tr>
          <td colspan="6" style="text-align: center; padding: 2rem; color: var(--text-muted);">
            No transaction records found.
          </td>
        </tr>
      `;
      return;
    }

    tbody.innerHTML = transactions.map(tx => {
      let badgeClass = 'badge-transfer';
      let amountSign = '';
      let amountColor = 'var(--text-primary)';

      if (tx.receiverAccountId === accountId && tx.senderAccountId === null) {
        badgeClass = 'badge-deposit';
        amountSign = '+';
        amountColor = '#34d399';
      } else if (tx.senderAccountId === accountId && tx.receiverAccountId === null) {
        badgeClass = 'badge-withdrawal';
        amountSign = '-';
        amountColor = '#fb7185';
      } else if (tx.receiverAccountId === accountId) {
        badgeClass = 'badge-deposit';
        amountSign = '+';
        amountColor = '#34d399';
      } else if (tx.senderAccountId === accountId) {
        badgeClass = 'badge-withdrawal';
        amountSign = '-';
        amountColor = '#fb7185';
      }

      const dateStr = new Date(tx.timestamp).toLocaleString();

      return `
        <tr>
          <td><strong style="color: var(--accent-cyan); font-family: monospace;">${tx.transactionRef}</strong></td>
          <td><span class="badge ${badgeClass}">${tx.transactionType}</span></td>
          <td style="font-weight: 700; color: ${amountColor};">${amountSign}$${tx.amount.toFixed(2)}</td>
          <td style="color: var(--text-secondary); font-size: 0.85rem;">${dateStr}</td>
          <td>${tx.description}</td>
          <td style="font-size: 0.85rem; color: var(--text-muted);">
            ${tx.senderAccountId ? 'Sender Acc ID: ' + tx.senderAccountId : ''} 
            ${tx.receiverAccountId ? 'Receiver Acc ID: ' + tx.receiverAccountId : ''}
          </td>
        </tr>
      `;
    }).join('');
  }

  static renderAdminDashboard() {
    // Total Vault Balance
    const vaultTotal = AdminService.getTotalVaultBalance();
    document.getElementById('admin-vault-total').textContent = `$${vaultTotal.toLocaleString('en-US', { minimumFractionDigits: 2 })}`;

    const customers = AdminService.getAllCustomersWithAccounts();
    document.getElementById('admin-total-customers').textContent = customers.length;

    const txs = AdminService.getAllSystemTransactions();
    document.getElementById('admin-total-transactions').textContent = txs.length;

    // Render Customers Table
    this.renderAdminCustomerTable(customers);
    
    // Render All Transactions Stream
    this.renderAdminTransactionStream(txs);
  }

  static renderAdminCustomerTable(customers) {
    const tbody = document.getElementById('admin-customers-tbody');
    if (!tbody) return;

    if (customers.length === 0) {
      tbody.innerHTML = `<tr><td colspan="7" style="text-align:center; padding:2rem; color:var(--text-muted);">No customer records found.</td></tr>`;
      return;
    }

    tbody.innerHTML = customers.map(c => `
      <tr>
        <td><strong>#${c.userId}</strong></td>
        <td style="font-weight: 600;">${c.fullName}</td>
        <td><span style="font-family: monospace; color: var(--accent-cyan);">${c.accountNumber}</span></td>
        <td>$${c.balance.toFixed(2)}</td>
        <td style="color: var(--text-secondary); font-size: 0.85rem;">${c.email}</td>
        <td><span class="badge badge-active">${c.status}</span></td>
        <td>
          <button class="btn btn-danger btn-sm delete-customer-btn" data-userid="${c.userId}" data-name="${c.fullName}">
            Delete
          </button>
        </td>
      </tr>
    `).join('');
  }

  static renderAdminTransactionStream(transactions) {
    const tbody = document.getElementById('admin-tx-tbody');
    if (!tbody) return;

    if (transactions.length === 0) {
      tbody.innerHTML = `<tr><td colspan="6" style="text-align:center; padding:2rem; color:var(--text-muted);">No system transactions logged.</td></tr>`;
      return;
    }

    tbody.innerHTML = transactions.map(tx => `
      <tr>
        <td><strong style="font-family: monospace; color: var(--accent-cyan);">${tx.transactionRef}</strong></td>
        <td><span class="badge badge-transfer">${tx.transactionType}</span></td>
        <td style="font-weight: 700;">$${tx.amount.toFixed(2)}</td>
        <td style="font-size: 0.85rem; color: var(--text-secondary);">${tx.senderNumber} ➔ ${tx.receiverNumber}</td>
        <td style="font-size: 0.85rem; color: var(--text-muted);">${new Date(tx.timestamp).toLocaleString()}</td>
        <td>${tx.description}</td>
      </tr>
    `).join('');
  }

  static openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) modal.classList.add('active');
  }

  static closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) modal.classList.remove('active');
  }
}
