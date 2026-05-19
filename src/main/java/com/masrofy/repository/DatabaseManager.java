package com.masrofy.repository;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * Singleton class responsible for managing the application's database connection.
 *
 * <p>
 * This class initializes the SQLite database, creates required tables,
 * and provides a single shared Connection instance across the application.
 * </p>
 *
 * <p>
 * It uses the Singleton design pattern with double-checked locking
 * to ensure thread-safe lazy initialization.
 * </p>
 *
 * <p>
 * The database is stored locally in the user's AppData directory.
 * </p>
 *
 * @author Team Coders
 * @version 1.0
 */
public class DatabaseManager {

    private static volatile DatabaseManager instance;
    private Connection connection;
    //private static final String DB_URL = "jdbc:sqlite:masrofy.db";
    //
    private static final String DB_URL = "jdbc:sqlite:" + getDbPath();

    private static String getDbPath() {
        String appDataPath = System.getProperty("user.home")
                + "\\AppData\\Local\\Masrofy";
        File dir = new File(appDataPath);
        if (!dir.exists()) dir.mkdirs();
        return appDataPath + "\\masrofy.db";
    }

    // Private constructor - Singleton Pattern
    private DatabaseManager() {}

    /**
     * Returns the single instance of DatabaseManager.
     * Thread-safe using double-checked locking as per Singleton pattern.
     * @return DatabaseManager instance
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }

    /**
     * Returns active database connection.
     * @return Connection object
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Initializes the database connection and creates all necessary tables.
     *
     * <p>
     * This method establishes a connection to the SQLite database
     * and ensures that all required tables are created if they do not already exist.
     * </p>
     */
    public void initializeDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Database connected successfully!");
            createTables();
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
    }

    /**
     * Creates all required tables if they don't exist.
     */
    private void createTables() {
        try {
            Statement stmt = connection.createStatement();

            // Users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    userId TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    email TEXT,
                    pin TEXT NOT NULL
                )
            """);

            // Budget Cycles table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS budget_cycles (
                    cycleId TEXT PRIMARY KEY,
                    totalBudget REAL NOT NULL,
                    startDate TEXT NOT NULL,
                    endDate TEXT NOT NULL
                )
            """);

            // Transactions table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    transactionId TEXT PRIMARY KEY,
                    amount REAL NOT NULL,
                    date TEXT NOT NULL,
                    category TEXT,
                    description TEXT,
                    cycleId TEXT,
                    FOREIGN KEY (cycleId) REFERENCES budget_cycles(cycleId)
                )
            """);

            // Daily Budgets table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS daily_budgets (
                    date TEXT PRIMARY KEY,
                    safeDailyLimit REAL,
                    remainingAmount REAL,
                    rolloverAmount REAL,
                    cycleId TEXT,
                    FOREIGN KEY (cycleId) REFERENCES budget_cycles(cycleId)
                )
            """);

            System.out.println("All tables created successfully!");
            stmt.close();

        } catch (Exception e) {
            System.out.println("Error creating tables: " + e.getMessage());
        }
    }

    /**
     * Closes the database connection.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (Exception e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
}