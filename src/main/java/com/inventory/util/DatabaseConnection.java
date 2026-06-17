package com.inventory.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection.java
 * --------------------------------------------------------------------
 * Single, centralized place that knows HOW to connect to MySQL.
 *
 * WHY A SEPARATE CLASS FOR THIS? (interview talking point)
 * If every DAO method opened its own connection using hard-coded
 * URL/username/password, then changing the database location or
 * credentials would mean editing many files. By centralizing the
 * connection logic in one utility class, we follow the DRY principle
 * (Don't Repeat Yourself) and make the app easy to reconfigure.
 *
 * IMPORTANT: Update DB_USERNAME and DB_PASSWORD below to match your
 * own local MySQL setup before running the application.
 * --------------------------------------------------------------------
 */
public class DatabaseConnection {

    // JDBC URL: protocol + sub-protocol + host + port + database name
    private static final String DB_URL = "jdbc:mysql://localhost:3306/inventory_db";

    // TODO: change these to match your MySQL installation
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "Pramani#1209";

    /**
     * Private constructor prevents this utility class from being
     * instantiated (e.g., "new DatabaseConnection()"). It only ever
     * needs to be used through its static method.
     */
    private DatabaseConnection() {
    }

    /**
     * Opens and returns a new Connection to the inventory_db database.
     *
     * We deliberately return a brand-new Connection on every call rather
     * than reusing a single shared Connection. Each DAO method opens
     * this connection in a try-with-resources block and closes it
     * immediately after use, which is the simplest and safest pattern
     * for a beginner console application (no connection-pool needed).
     *
     * @return an open java.sql.Connection to inventory_db
     * @throws SQLException if the database cannot be reached
     *         (wrong credentials, MySQL not running, driver not found, etc.)
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }
}
