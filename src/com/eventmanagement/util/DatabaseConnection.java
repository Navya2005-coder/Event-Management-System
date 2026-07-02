package com.eventmanagement.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection – Singleton utility class for JDBC connectivity.
 *
 * OOP Concept: Encapsulation
 *   – All connection details are private; only getConnection() is public.
 *
 * OOP Concept: Abstraction
 *   – Callers use getConnection() without knowing JDBC internals.
 */
public class DatabaseConnection {

    // ── Configuration – update these for your environment ──────────────
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/event_management_db";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "Navya@2005"; 
    private static final String DRIVER      = "com.mysql.cj.jdbc.Driver";

    /** Singleton instance */
    private static DatabaseConnection instance;

    // Private constructor prevents external instantiation (Singleton pattern)
    private DatabaseConnection() {}

    /**
     * Returns the single DatabaseConnection instance.
     * Thread-safe via synchronized.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Opens and returns a new JDBC Connection.
     * Caller is responsible for closing the connection.
     *
     * @return live Connection object
     * @throws SQLException if the connection cannot be established
     */
    public Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. "
                + "Add mysql-connector-j-*.jar to your classpath.", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Safely closes a Connection, swallowing any SQLException so that
     * callers do not need a nested try/catch in finally blocks.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
