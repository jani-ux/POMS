package com.postoffice.database;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void checkAndCreateTables() {
        System.out.println("\n=== CHECKING DATABASE TABLES ===");

        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("❌ No database connection");
                return;
            }

            // Check if tables exist
            boolean tablesExist = checkTablesExist(conn);

            if (!tablesExist) {
                System.out.println("Tables not found. Creating them...");
                createTables(conn);
                insertSampleData(conn);
                System.out.println("✅ Database setup complete!");
            } else {
                System.out.println("✅ Tables already exist. Skipping creation.");
            }

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }

    private static boolean checkTablesExist(Connection conn) {
        try {
            String[] tables = {"branches", "employees", "customers", "parcels", "transactions"};

            for (String table : tables) {
                var stmt = conn.createStatement();
                var rs = stmt.executeQuery(
                        "SELECT name FROM sqlite_master WHERE type='table' AND name='" + table + "'"
                );

                if (!rs.next()) {
                    System.out.println("❌ Table missing: " + table);
                    return false;
                }
                rs.close();
                stmt.close();
            }
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    private static void createTables(Connection conn) throws Exception {
        // Same CREATE TABLE statements as in DataGrip SQL
        String[] sqlStatements = {
                "CREATE TABLE branches (branch_id INTEGER PRIMARY KEY AUTOINCREMENT, branch_name TEXT NOT NULL, address TEXT NOT NULL, phone TEXT)",
                "CREATE TABLE employees (employee_id INTEGER PRIMARY KEY AUTOINCREMENT, first_name TEXT NOT NULL, last_name TEXT NOT NULL, email TEXT UNIQUE NOT NULL, phone TEXT, role TEXT NOT NULL, username TEXT UNIQUE NOT NULL, password TEXT NOT NULL, branch_id INTEGER, FOREIGN KEY (branch_id) REFERENCES branches(branch_id))",
                "CREATE TABLE customers (customer_id INTEGER PRIMARY KEY AUTOINCREMENT, first_name TEXT NOT NULL, last_name TEXT NOT NULL, email TEXT UNIQUE, phone TEXT NOT NULL, address TEXT NOT NULL, registered_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
                "CREATE TABLE parcels (parcel_id INTEGER PRIMARY KEY AUTOINCREMENT, tracking_id TEXT UNIQUE NOT NULL, weight REAL NOT NULL, sender_id INTEGER NOT NULL, receiver_id INTEGER NOT NULL, sender_address TEXT NOT NULL, receiver_address TEXT NOT NULL, status TEXT DEFAULT 'REGISTERED', postage_cost REAL NOT NULL, registered_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, employee_id INTEGER, branch_id INTEGER, FOREIGN KEY (sender_id) REFERENCES customers(customer_id), FOREIGN KEY (receiver_id) REFERENCES customers(customer_id), FOREIGN KEY (employee_id) REFERENCES employees(employee_id), FOREIGN KEY (branch_id) REFERENCES branches(branch_id))",
                "CREATE TABLE transactions (transaction_id INTEGER PRIMARY KEY AUTOINCREMENT, parcel_id INTEGER NOT NULL, amount REAL NOT NULL, payment_method TEXT NOT NULL, payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, employee_id INTEGER, FOREIGN KEY (parcel_id) REFERENCES parcels(parcel_id), FOREIGN KEY (employee_id) REFERENCES employees(employee_id))"
        };

        Statement stmt = conn.createStatement();
        for (String sql : sqlStatements) {
            stmt.execute(sql);
            System.out.println("✅ Created table");
        }
        stmt.close();
    }

    private static void insertSampleData(Connection conn) throws Exception {
        Statement stmt = conn.createStatement();

        // Insert only if tables are empty
        var rs = stmt.executeQuery("SELECT COUNT(*) as count FROM employees");
        rs.next();
        if (rs.getInt("count") == 0) {
            stmt.execute("INSERT INTO branches (branch_name, address, phone) VALUES ('Main Branch', '123 Main St', '0111111111')");
            stmt.execute("INSERT INTO employees (first_name, last_name, email, phone, role, username, password, branch_id) VALUES ('Admin', 'User', 'admin@post.com', '0112223333', 'ADMIN', 'admin', 'admin123', 1)");
            System.out.println("✅ Inserted sample data");
        }

        rs.close();
        stmt.close();
    }
}