package com.bank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton Database Connection Utility for MySQL JDBC.
 */
public class DBConnection {

    // Configurable Database Constants (Defaults to localhost:3306/online_banking_db)
    private static final String URL = System.getProperty("db.url", 
            System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/online_banking_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"));
    private static final String USER = System.getProperty("db.user", 
            System.getenv().getOrDefault("DB_USER", "root"));
    private static final String PASSWORD = System.getProperty("db.password", 
            System.getenv().getOrDefault("DB_PASSWORD", "root"));

    static {
        try {
            // Explicitly load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[CRITICAL ERROR] MySQL JDBC Driver not found in classpath!");
            e.printStackTrace();
        }
    }

    private DBConnection() {
        // Private constructor for singleton pattern
    }

    /**
     * Obtains a new JDBC connection to the MySQL database.
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Utility method to test database connectivity.
     * @return true if database connection can be established, false otherwise.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public static String getDbUrl() {
        return URL;
    }
}
