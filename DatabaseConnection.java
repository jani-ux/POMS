package com.postoffice.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String DATABASE_URL = "jdbc:sqlite:C:/Users/janit/OneDrive/Desktop/CMIS/PostOfficeManagementSystem/database/post_office.db";

    // Don't use static connection - create new connection each time
    // private static Connection connection = null; // REMOVE THIS

    static {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            System.out.println("✅ SQLite JDBC Driver loaded.");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ SQLite JDBC driver not found!");
            e.printStackTrace();
        }
    }

    // Create NEW connection each time
    public static Connection getConnection() {
        try {
            // Create directory if it doesn't exist
            java.io.File dbFile = new java.io.File(DATABASE_URL.substring(12)); // Remove "jdbc:sqlite:" prefix
            java.io.File dbDir = dbFile.getParentFile();
            if (dbDir != null && !dbDir.exists()) {
                dbDir.mkdirs();
            }

            // Create NEW connection
            Connection connection = DriverManager.getConnection(DATABASE_URL);

            // Enable foreign keys
            connection.createStatement().execute("PRAGMA foreign_keys = ON;");

            // Set auto-commit to true (default)
            connection.setAutoCommit(true);

            return connection;

        } catch (SQLException e) {
            System.err.println("❌ Failed to create database connection!");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // REMOVE closeConnection() method or make it close specific connection
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    public static void testConnection() {
        try {
            System.out.println("\n=== DATABASE CONNECTION TEST ===");
            System.out.println("URL: " + DATABASE_URL);

            // Test creating a new connection
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Status: CONNECTED");

                // List tables
                var stmt = conn.createStatement();
                var rs = stmt.executeQuery(
                        "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name"
                );

                System.out.println("📊 Tables found:");
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.println("   " + count + ". " + rs.getString("name"));
                }

                rs.close();
                stmt.close();
                closeConnection(conn); // Close this test connection
            } else {
                System.out.println("❌ Status: NOT CONNECTED");
            }

        } catch (Exception e) {
            System.err.println("❌ Test failed: " + e.getMessage());
        }
    }
}