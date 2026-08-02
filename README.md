# Apex Global Bank - Online Banking Web Application & Java Backend

[![Web App](https://img.shields.io/badge/Web%20App-HTML5%20%2F%20CSS3%20%2F%20ES6-blue.svg)](index.html)
[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.x-blue.svg)](sql/banking.sql)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A complete, production-ready, full-featured **Online Banking System Web Application** built with modern Glassmorphism UI, HTML5, Vanilla CSS3, ES6 JavaScript, persistent LocalStorage State Engine, and Core Java / JDBC / MySQL backend.

Designed as a portfolio project suitable for Computer Science final-year students and campus recruitment (e.g., Cognizant GenC / GenC Elevate).

---

## 🌐 Web Application Features

### 🎨 1. Modern Glassmorphism UI & Design System
- **Theme**: Dark obsidian glassmorphism (`#0b0f19` base) with vibrant neon cyan (`#00f2fe`) and indigo (`#4facfe`) gradient accents.
- **Typography**: Google Fonts **Outfit** (display headings) and **Inter** (body text).
- **Micro-Animations**: Smooth hover card lifts, glowing borders, modal transitions, toast slide-in alerts, and copy-to-clipboard buttons.

### 🔐 2. Authentication & Session Management
- **Landing Hero**: Live feature stats, Customer Login form, Admin Login tab, and Customer Registration modal.
- **Pre-Seeded Demo Credentials**:
  - **Customer 1**: Username: `john_doe` | Password: `User@123` (Acc #: `100000000001`, Balance: $5,000.00)
  - **Customer 2**: Username: `jane_smith` | Password: `User@123` (Acc #: `100000000002`, Balance: $2,500.00)
  - **Admin Control**: Username: `admin` | Password: `Admin@123`

### 💳 3. Customer Banking Dashboard
- **Real-Time Account Balance**: Live balance card with visibility toggle ($ visor).
- **12-Digit Account Number**: Instant "Copy to Clipboard" functionality.
- **Deposit Funds**: Preset quick chips (+$100, +$500, +$1,000) or custom input.
- **Withdraw Funds**: Balance validation and overdraft protection.
- **Atomic Money Transfer**: Recipient account lookup, instant balance debit/credit, transaction reference generator, and printable digital receipt.
- **Transaction History**: Filter by type (`ALL`, `DEPOSIT`, `WITHDRAWAL`, `TRANSFER`), color-coded transaction badges.

### 🛠️ 4. Administrator Control Panel
- **System Metrics Overview**: Aggregate total vault deposits, total active customer count, total logged transactions.
- **Customer Directory**: Real-time search filter by name, email, or account number; customer deletion.
- **System Audit Stream**: Complete stream of all financial transactions across all accounts.

---

## 🛠️ Technology Stack

- **Programming Language**: Java 17+ (Core Java, OOPs, Collections, Exception Handling, Streams)
- **Database Connection**: JDBC (Java Database Connectivity) with `PreparedStatement` (SQL Injection Safe)
- **Database Engine**: MySQL 8.x (InnoDB engine with FK integrity constraints)
- **Build System**: Apache Maven
- **Architecture**: Layered Architecture (Model - DAO - Service - Database - Utility - CLI Menu)

---

## 📁 Repository Structure

```
OnlineBankingSystem/
│
├── pom.xml                               # Maven project dependencies & build config
├── .gitignore                            # Standard Java/IDE git ignore rules
├── LICENSE                               # MIT Open-Source License
├── README.md                             # Comprehensive project documentation
│
├── sql/
│   └── banking.sql                       # Complete MySQL schema & initial seed data
│
└── src/
    └── main/
        └── java/
            └── com/
                └── bank/
                    ├── Main.java         # Application Entry Point
                    │
                    ├── database/
                    │   └── DBConnection.java       # Singleton MySQL Connection Manager
                    │
                    ├── model/
                    │   ├── User.java               # User entity (Customer / Admin)
                    │   ├── Account.java            # Customer Bank Account entity
                    │   ├── Transaction.java        # Financial transaction entity
                    │   ├── Role.java               # Auth Role Enum (CUSTOMER, ADMIN)
                    │   └── TransactionType.java    # Transaction Type Enum (DEPOSIT, WITHDRAWAL, TRANSFER)
                    │
                    ├── dao/
                    │   ├── UserDAO.java            # User CRUD operations
                    │   ├── AccountDAO.java         # Account balance & query operations
                    │   └── TransactionDAO.java     # Transaction audit log persistence
                    │
                    ├── service/
                    │   ├── AuthenticationService.java  # Registration & Login logic
                    │   ├── UserService.java            # Customer banking & transfer transaction manager
                    │   └── AdminService.java           # Admin operations service
                    │
                    ├── util/
                    │   ├── ValidationUtil.java         # Regex validators
                    │   ├── PasswordUtil.java           # SHA-256 Password Hashing
                    │   └── AccountNumberGenerator.java # 12-digit account number generator
                    │
                    └── menu/
                        ├── MainMenu.java           # Top-level CLI Navigation
                        ├── CustomerMenu.java       # Customer Dashboard CLI
                        └── AdminMenu.java          # Admin Control CLI
```

---

## 📊 Entity Relationship (ER) Diagram

```mermaid
erDiagram
    users ||--o| accounts : "owns (1:1)"
    accounts ||--o{ transactions : "initiates sender (1:N)"
    accounts ||--o{ transactions : "receives target (1:N)"
    
    users {
        int user_id PK
        string full_name
        string email UK
        string phone
        string address
        string username UK
        string password_hash
        string role
        string status
        timestamp created_at
    }

    accounts {
        int account_id PK
        string account_number UK
        int user_id FK
        decimal balance
        string account_type
        timestamp created_at
    }

    transactions {
        int transaction_id PK
        string transaction_ref UK
        int sender_account_id FK
        int receiver_account_id FK
        string transaction_type
        decimal amount
        string description
        timestamp timestamp
    }

    admins {
        int admin_id PK
        string username UK
        string password_hash
        string full_name
        string email UK
        timestamp created_at
    }
```

---

## 📐 UML Class Diagram

```mermaid
classDiagram
    class User {
        -int userId
        -String fullName
        -String email
        -String phone
        -String address
        -String username
        -String passwordHash
        -Role role
        -String status
        +getUserId() int
        +getFullName() String
        +getEmail() String
    }

    class Account {
        -int accountId
        -String accountNumber
        -int userId
        -double balance
        -String accountType
        +getBalance() double
        +setBalance(double balance)
    }

    class Transaction {
        -int transactionId
        -String transactionRef
        -Integer senderAccountId
        -Integer receiverAccountId
        -TransactionType transactionType
        -double amount
        -String description
    }

    class DBConnection {
        +getConnection() Connection$
        +testConnection() boolean$
    }

    class UserDAO {
        +createUser(User, Connection) int
        +getUserByUsername(String) User
        +updateProfile(User) boolean
        +deleteUser(int) boolean
    }

    class AccountDAO {
        +createAccount(Account, Connection) int
        +getAccountByUserId(int) Account
        +getAccountByNumber(String) Account
        +updateBalance(int, double, Connection) boolean
        +getTotalBankBalance() double
    }

    class TransactionDAO {
        +logTransaction(Transaction, Connection) boolean
        +getTransactionsByAccountId(int) List~Transaction~
        +getAllTransactions() List~Transaction~
    }

    class UserService {
        -UserDAO userDAO
        -AccountDAO accountDAO
        -TransactionDAO transactionDAO
        +deposit(int, double) boolean
        +withdraw(int, double) boolean
        +transferMoney(int, String, double, String) boolean
    }

    class AuthenticationService {
        +registerCustomer(...) User
        +authenticateUser(String, String) User
        +authenticateAdmin(String, String) boolean
    }

    UserService --> UserDAO
    UserService --> AccountDAO
    UserService --> TransactionDAO
    AuthenticationService --> UserDAO
    AuthenticationService --> AccountDAO
```

---

## 🗄️ Database Setup Instructions

1. **Start MySQL Server**: Ensure MySQL Server (version 8.0 or later) is installed and running.
2. **Execute Database Script**: Run `sql/banking.sql` using MySQL Workbench, DBeaver, or Command Line:
   ```bash
   mysql -u root -p < sql/banking.sql
   ```
3. **Database Credentials Configuration**:
   The application reads credentials from environment variables or defaults to:
   - **URL**: `jdbc:mysql://localhost:3306/online_banking_db`
   - **DB User**: `root`
   - **DB Password**: `root`
   
   *(You can set system environment variables `DB_USER` and `DB_PASSWORD` or pass JVM flags `-Ddb.user=youruser -Ddb.password=yourpass`)*

### Default Seed Credentials

| Role | Username | Password | Account Number | Initial Balance |
| :--- | :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `Admin@123` | N/A | N/A |
| **Customer 1** | `john_doe` | `User@123` | `100000000001` | $5,000.00 |
| **Customer 2** | `jane_smith` | `User@123` | `100000000002` | $2,500.00 |

---

## 🚀 How to Run the Application

### Option A: Using Maven Wrapper (No Global `mvn` Installation Required)
A custom Maven launcher [`mvnw.cmd`](file:///c:/Users/Gowtham/OneDrive/Documents/OnileBankingSystem/mvnw.cmd) is included in the project directory.

Run in terminal:
```powershell
# Compile the project using Maven Wrapper
.\mvnw.cmd clean compile

# Run the Banking Application
.\mvnw.cmd exec:java
```

---

### Option B: Standalone Mode (No Maven Needed At All)
The project includes a standalone MySQL Connector JAR in `lib/mysql-connector-j-8.3.0.jar` along with automated batch scripts.

1. Double-click [`compile.bat`](file:///c:/Users/Gowtham/OneDrive/Documents/OnileBankingSystem/compile.bat) or run `.\compile.bat` to compile Java sources.
2. Double-click [`run.bat`](file:///c:/Users/Gowtham/OneDrive/Documents/OnileBankingSystem/run.bat) or run `.\run.bat` to launch the application.

Or via PowerShell:
```powershell
# Compile
javac -encoding UTF-8 -cp "lib/*" -d "target/classes" (Get-ChildItem -Recurse -Filter "*.java" src).FullName

# Execute
java -cp "lib/*;target/classes" com.bank.Main
```

---

### Option C: Using IntelliJ IDEA / Eclipse
1. Open IDE -> **File** -> **Open...** -> Select `OnlineBankingSystem` directory.
2. If using IntelliJ IDEA, it will automatically detect `pom.xml`.
3. Open [`src/main/java/com/bank/Main.java`](file:///c:/Users/Gowtham/OneDrive/Documents/OnileBankingSystem/src/main/java/com/bank/Main.java), right-click and select **Run 'Main.main()'**.

---

### Option D: Enable `mvn` Globally in Windows (Optional)
If you want the standard `mvn` command to work globally in any command prompt:
1. Open Start Menu -> Search **"Edit the system environment variables"**.
2. Click **Environment Variables...**
3. Under *System variables* (or *User variables*), select **Path** and click **Edit...**.
4. Click **New** and add the following directory path:
   `C:\Users\Gowtham\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin`
5. Click **OK** on all windows, open a new Terminal, and test: `mvn -version`.

---

## 💻 Sample Console Outputs

### 1. Main System Menu
```text
*****************************************************************
*                                                               *
*               ONLINE BANKING SYSTEM (JAVA & JDBC)             *
*                Portfolio Project for GenC / CS                *
*                                                               *
*****************************************************************

========================================================
               ONLINE BANKING SYSTEM                    
========================================================
 1. Customer Login
 2. Customer Registration (New Account)
 3. Admin Login
 4. Test Database Connection Status
 5. Exit Application
========================================================
Please enter your choice (1-5): 1
```

### 2. Customer Login & Money Transfer Execution
```text
--- CUSTOMER LOGIN ---
Username: john_doe
Password: User@123

✅ Login Successful! Welcome back, John Doe.

========================================================
              CUSTOMER BANKING DASHBOARD                
========================================================
 Welcome, John Doe [ID: 1]
--------------------------------------------------------
 1. View My Profile
 2. Update Profile
 3. Check Account Balance
 4. Deposit Money
 5. Withdraw Money
 6. Transfer Money
 7. View Transaction History
 8. Change Password
 9. Logout
========================================================
Select an option (1-9): 6

--- Initiate Fund Transfer ---
Enter Recipient's 12-digit Account Number: 100000000002
Enter Transfer Amount ($): 500.00
Enter Remarks/Note (Optional): Project Payment

✅ Successfully transferred $500.00 to Account 100000000002!
--------------------------------------------------------
 Account Number: 100000000001
 Available Balance: $4500.00
--------------------------------------------------------
```

### 3. Customer Transaction Audit History
```text
-----------------------------------------------------------------------------------------------
                                     TRANSACTION HISTORY                                       
-----------------------------------------------------------------------------------------------
Reference        | Type         | Amount ($) | Timestamp    | Description          | Details
-----------------------------------------------------------------------------------------------
TRF-8F92A1B0     | TRANSFER     | $   500.00 | 2026-08-01   | Project Payment      | SenderAcc:1 ReceiverAcc:2
DEP-SEED-001     | DEPOSIT      | $  5000.00 | 2026-08-01   | Initial Deposit      | SenderAcc:N/A ReceiverAcc:1
-----------------------------------------------------------------------------------------------
```

### 4. Admin Supervision Panel
```text
========================================================
              ADMINISTRATOR BANKING CONTROL             
========================================================
 1. View All Customers
 2. Search Customer
 3. Delete Customer Account
 4. View System-Wide Transactions
 5. View Total Bank Vault Balance
 6. Logout Admin
========================================================
Select Admin Option (1-6): 5

========================================================
  TOTAL BANK VAULT DEPOSITS: $7,500.00
========================================================
```

---

## 🛡️ Key Architectural & Security Principles

1. **SQL Injection Prevention**: 100% of SQL operations utilize JDBC `PreparedStatement` parameterized binding; no concatenated raw SQL strings.
2. **Transaction Integrity & Atomicity**: Financial transactions enforce `conn.setAutoCommit(false)` across multi-statement updates (balance debit, credit, transaction record). Exceptions automatically invoke `conn.rollback()`.
3. **Data Encapsulation**: Private fields with accessor methods in domain models (`User`, `Account`, `Transaction`).
4. **Clean Abstraction**: DAO interfaces decouple business services from MySQL-specific JDBC persistence.
5. **Robust Exception Handling**: Custom validation exceptions, resource auto-closing (`try-with-resources`), and user-friendly error messages without stack trace leakage to customers.

---

## 🚀 Future Enhancements

- [ ] **Spring Boot REST APIs**: Convert core services into RESTful web services.
- [ ] **Frontend Web Portal**: Integrate React.js / HTML5 UI for modern browser experience.
- [ ] **Two-Factor Authentication (2FA)**: Add email/SMS OTP verification during login and transfer.
- [ ] **PDF Statement Generation**: Export transaction history into PDF statement reports.

---

## 📜 License

This project is licensed under the [MIT License](LICENSE) - feel free to use and modify for learning and portfolio purposes.
