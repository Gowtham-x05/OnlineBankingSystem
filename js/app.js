/**
 * Apex Global Bank - Main Entry Point & Event Controller
 */
import { DBStore } from './data.js';
import { AuthService } from './auth.js';
import { BankingService } from './bank.js';
import { AdminService } from './admin.js';
import { UIRenderer } from './ui.js';

document.addEventListener('DOMContentLoaded', () => {
  // Initialize Database Storage
  DBStore.init();

  // Check active session
  const session = DBStore.getSession();
  if (session) {
    if (session.role === 'ADMIN') {
      UIRenderer.switchView('admin-dashboard');
      UIRenderer.renderAdminDashboard();
    } else {
      UIRenderer.switchView('customer-dashboard');
      UIRenderer.renderCustomerDashboard(session);
    }
  } else {
    UIRenderer.switchView('landing-view');
  }

  // Bind Event Listeners
  bindAuthEvents();
  bindCustomerEvents();
  bindAdminEvents();
  bindModalEvents();
});

/* ==========================================================================
   AUTH & LOGIN EVENTS
   ========================================================================== */
function bindAuthEvents() {
  // Auth Tabs (Customer Login vs Admin Login)
  const tabCustomer = document.getElementById('tab-customer-login');
  const tabAdmin = document.getElementById('tab-admin-login');
  const formCustomer = document.getElementById('form-customer-login');
  const formAdmin = document.getElementById('form-admin-login');

  if (tabCustomer && tabAdmin) {
    tabCustomer.addEventListener('click', () => {
      tabCustomer.classList.add('active');
      tabAdmin.classList.remove('active');
      formCustomer.classList.remove('hidden');
      formAdmin.classList.add('hidden');
    });

    tabAdmin.addEventListener('click', () => {
      tabAdmin.classList.add('active');
      tabCustomer.classList.remove('active');
      formAdmin.classList.remove('hidden');
      formCustomer.classList.add('hidden');
    });
  }

  // Customer Login Submission
  if (formCustomer) {
    formCustomer.addEventListener('submit', async (e) => {
      e.preventDefault();
      const username = document.getElementById('login-cust-username').value;
      const pass = document.getElementById('login-cust-password').value;

      try {
        const user = await AuthService.loginCustomer(username, pass);
        UIRenderer.showToast(`Welcome back, ${user.fullName}!`, 'success');
        UIRenderer.switchView('customer-dashboard');
        UIRenderer.renderCustomerDashboard(user);
        formCustomer.reset();
      } catch (err) {
        UIRenderer.showToast(err.message, 'error');
      }
    });
  }

  // Admin Login Submission
  if (formAdmin) {
    formAdmin.addEventListener('submit', async (e) => {
      e.preventDefault();
      const username = document.getElementById('login-admin-username').value;
      const pass = document.getElementById('login-admin-password').value;

      try {
        const adminUser = await AuthService.loginAdmin(username, pass);
        UIRenderer.showToast("Administrator Control Authenticated!", 'success');
        UIRenderer.switchView('admin-dashboard');
        UIRenderer.renderAdminDashboard();
        formAdmin.reset();
      } catch (err) {
        UIRenderer.showToast(err.message, 'error');
      }
    });
  }

  // Customer Registration Form Submission
  const formRegister = document.getElementById('form-register-customer');
  if (formRegister) {
    formRegister.addEventListener('submit', async (e) => {
      e.preventDefault();
      const payload = {
        fullName: document.getElementById('reg-fullname').value,
        email: document.getElementById('reg-email').value,
        phone: document.getElementById('reg-phone').value,
        address: document.getElementById('reg-address').value,
        username: document.getElementById('reg-username').value,
        password: document.getElementById('reg-password').value,
        accountType: document.getElementById('reg-account-type').value,
        initialDeposit: document.getElementById('reg-initial-deposit').value
      };

      try {
        const newCustomer = await AuthService.registerCustomer(payload);
        UIRenderer.showToast(`🎉 Registration Successful! Welcome ${newCustomer.fullName}.`, 'success');
        UIRenderer.closeModal('modal-register');
        formRegister.reset();

        // Auto login
        const loggedUser = await AuthService.loginCustomer(newCustomer.username, payload.password);
        UIRenderer.switchView('customer-dashboard');
        UIRenderer.renderCustomerDashboard(loggedUser);
      } catch (err) {
        UIRenderer.showToast(err.message, 'error');
      }
    });
  }

  // Global Logout Button
  const logoutBtn = document.getElementById('nav-logout-btn');
  if (logoutBtn) {
    logoutBtn.addEventListener('click', () => {
      AuthService.logout();
      UIRenderer.showToast("Logged out successfully.", 'info');
      UIRenderer.switchView('landing-view');
    });
  }
}

/* ==========================================================================
   CUSTOMER DASHBOARD EVENTS
   ========================================================================== */
function bindCustomerEvents() {
  // Quick Action Buttons
  document.getElementById('action-deposit-btn')?.addEventListener('click', () => UIRenderer.openModal('modal-deposit'));
  document.getElementById('action-withdraw-btn')?.addEventListener('click', () => UIRenderer.openModal('modal-withdraw'));
  document.getElementById('action-transfer-btn')?.addEventListener('click', () => UIRenderer.openModal('modal-transfer'));
  document.getElementById('action-profile-btn')?.addEventListener('click', () => {
    const session = DBStore.getSession();
    if (session) {
      document.getElementById('prof-fullname').value = session.fullName;
      document.getElementById('prof-email').value = session.email;
      document.getElementById('prof-phone').value = session.phone;
      document.getElementById('prof-address').value = session.address;
    }
    UIRenderer.openModal('modal-profile');
  });

  // Balance Visibility Toggle
  const toggleVisBtn = document.getElementById('toggle-balance-vis');
  if (toggleVisBtn) {
    toggleVisBtn.addEventListener('click', () => {
      const balanceEl = document.getElementById('dash-account-balance');
      if (balanceEl.textContent.includes('••••')) {
        const realBal = balanceEl.getAttribute('data-balance');
        balanceEl.textContent = `$${parseFloat(realBal).toLocaleString('en-US', { minimumFractionDigits: 2 })}`;
      } else {
        balanceEl.textContent = '$ ••••••••';
      }
    });
  }

  // Copy Account Number
  const copyBtn = document.getElementById('copy-acc-number');
  if (copyBtn) {
    copyBtn.addEventListener('click', () => {
      const num = document.getElementById('dash-account-number').textContent;
      navigator.clipboard.writeText(num).then(() => {
        UIRenderer.showToast("Account number copied to clipboard!", 'info');
      });
    });
  }

  // Quick Amount Chips for Deposit & Withdrawal
  document.querySelectorAll('.chip-btn').forEach(chip => {
    chip.addEventListener('click', (e) => {
      const amount = e.target.getAttribute('data-amount');
      const targetInputId = e.target.getAttribute('data-input');
      if (targetInputId) {
        document.getElementById(targetInputId).value = amount;
      }
    });
  });

  // Deposit Form Submission
  const formDeposit = document.getElementById('form-deposit');
  if (formDeposit) {
    formDeposit.addEventListener('submit', (e) => {
      e.preventDefault();
      const session = DBStore.getSession();
      const amount = document.getElementById('deposit-amount').value;

      try {
        BankingService.deposit(session.userId, amount);
        UIRenderer.showToast(`✅ Deposit of $${parseFloat(amount).toFixed(2)} completed!`, 'success');
        UIRenderer.closeModal('modal-deposit');
        UIRenderer.renderCustomerDashboard(session);
        formDeposit.reset();
      } catch (err) {
        UIRenderer.showToast(err.message, 'error');
      }
    });
  }

  // Withdraw Form Submission
  const formWithdraw = document.getElementById('form-withdraw');
  if (formWithdraw) {
    formWithdraw.addEventListener('submit', (e) => {
      e.preventDefault();
      const session = DBStore.getSession();
      const amount = document.getElementById('withdraw-amount').value;

      try {
        BankingService.withdraw(session.userId, amount);
        UIRenderer.showToast(`✅ Withdrawal of $${parseFloat(amount).toFixed(2)} completed!`, 'success');
        UIRenderer.closeModal('modal-withdraw');
        UIRenderer.renderCustomerDashboard(session);
        formWithdraw.reset();
      } catch (err) {
        UIRenderer.showToast(err.message, 'error');
      }
    });
  }

  // Transfer Form Submission
  const formTransfer = document.getElementById('form-transfer');
  if (formTransfer) {
    formTransfer.addEventListener('submit', (e) => {
      e.preventDefault();
      const session = DBStore.getSession();
      const targetAcc = document.getElementById('transfer-target-acc').value;
      const amount = document.getElementById('transfer-amount').value;
      const note = document.getElementById('transfer-note').value;

      try {
        const result = BankingService.transferMoney(session.userId, targetAcc, amount, note);
        UIRenderer.showToast(`✅ Successfully transferred $${parseFloat(amount).toFixed(2)}!`, 'success');
        UIRenderer.closeModal('modal-transfer');
        
        // Show Digital Receipt Modal
        document.getElementById('receipt-ref').textContent = result.txRef;
        document.getElementById('receipt-amount').textContent = `$${result.amount.toFixed(2)}`;
        document.getElementById('receipt-sender').textContent = result.senderAccount.accountNumber;
        document.getElementById('receipt-receiver').textContent = result.receiverAccount.accountNumber;
        document.getElementById('receipt-time').textContent = new Date(result.timestamp).toLocaleString();
        UIRenderer.openModal('modal-receipt');

        UIRenderer.renderCustomerDashboard(session);
        formTransfer.reset();
      } catch (err) {
        UIRenderer.showToast(err.message, 'error');
      }
    });
  }

  // Transaction Filter Buttons
  document.querySelectorAll('.filter-btn').forEach(btn => {
    btn.addEventListener('click', (e) => {
      document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('btn-primary'));
      document.querySelectorAll('.filter-btn').forEach(b => b.classList.add('btn-outline'));
      e.target.classList.remove('btn-outline');
      e.target.classList.add('btn-primary');

      const filterType = e.target.getAttribute('data-filter');
      const session = DBStore.getSession();
      if (session) {
        const account = BankingService.getAccountByUserId(session.userId);
        let txs = BankingService.getTransactionsForUser(session.userId);
        if (filterType !== 'ALL') {
          txs = txs.filter(t => t.transactionType === filterType);
        }
        UIRenderer.renderTransactionTable(txs, account.accountId);
      }
    });
  });

  // Profile Update Form
  const formProfile = document.getElementById('form-profile');
  if (formProfile) {
    formProfile.addEventListener('submit', (e) => {
      e.preventDefault();
      const session = DBStore.getSession();
      const payload = {
        fullName: document.getElementById('prof-fullname').value,
        email: document.getElementById('prof-email').value,
        phone: document.getElementById('prof-phone').value,
        address: document.getElementById('prof-address').value
      };

      try {
        const updated = BankingService.updateUserProfile(session.userId, payload);
        UIRenderer.showToast("✅ Profile updated successfully!", 'success');
        UIRenderer.closeModal('modal-profile');
        UIRenderer.renderCustomerDashboard(updated);
      } catch (err) {
        UIRenderer.showToast(err.message, 'error');
      }
    });
  }
}

/* ==========================================================================
   ADMIN DASHBOARD EVENTS
   ========================================================================== */
function bindAdminEvents() {
  // Admin Search Customer Input
  const adminSearch = document.getElementById('admin-search-input');
  if (adminSearch) {
    adminSearch.addEventListener('input', (e) => {
      const query = e.target.value;
      const results = AdminService.searchCustomers(query);
      UIRenderer.renderAdminCustomerTable(results);
    });
  }

  // Delete Customer Action Delegation
  document.addEventListener('click', (e) => {
    if (e.target.classList.contains('delete-customer-btn')) {
      const userId = parseInt(e.target.getAttribute('data-userid'));
      const name = e.target.getAttribute('data-name');
      
      if (confirm(`⚠️ Are you sure you want to delete Customer '${name}' (ID: ${userId})?\nThis action will delete linked bank accounts.`)) {
        try {
          AdminService.deleteCustomer(userId);
          UIRenderer.showToast(`Deleted customer '${name}'!`, 'success');
          UIRenderer.renderAdminDashboard();
        } catch (err) {
          UIRenderer.showToast(err.message, 'error');
        }
      }
    }
  });
}

/* ==========================================================================
   MODAL CONTROLS
   ========================================================================== */
function bindModalEvents() {
  // Trigger Open Registration Modal from Landing
  document.getElementById('open-register-btn')?.addEventListener('click', () => UIRenderer.openModal('modal-register'));
  document.getElementById('hero-register-btn')?.addEventListener('click', () => UIRenderer.openModal('modal-register'));

  // Close Modals on Close Icon or Backdrop Click
  document.querySelectorAll('.modal-close, .modal-cancel-btn').forEach(btn => {
    btn.addEventListener('click', (e) => {
      const modal = e.target.closest('.modal-backdrop');
      if (modal) modal.classList.remove('active');
    });
  });

  document.querySelectorAll('.modal-backdrop').forEach(modal => {
    modal.addEventListener('click', (e) => {
      if (e.target === modal) modal.classList.remove('active');
    });
  });
}
