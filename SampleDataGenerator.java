package com.postoffice.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class SampleDataGenerator {

    public static void generateSampleData() {
        if (hasData()) {
            System.out.println("Sample data already exists.");
            return;
        }

        System.out.println("Generating sample data...");

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Generate sample customers
            generateCustomers(conn);
            // Generate sample employees
            generateEmployees(conn);
            // Generate sample parcels
            generateParcels(conn);

            System.out.println("Sample data generated successfully.");
        } catch (SQLException e) {
            System.err.println("Error generating sample data: " + e.getMessage());
        }
    }

    private static boolean hasData() {
        String sql = "SELECT COUNT(*) FROM parcels";
        try (Connection conn = DatabaseConnection.getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery(sql)) {
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private static void generateCustomers(Connection conn) throws SQLException {
        String[][] customers = {
                {"John", "Doe", "john@email.com", "0711234567", "123 Main St, Colombo"},
                {"Jane", "Smith", "jane@email.com", "0717654321", "456 Park Ave, Kandy"},
                {"Bob", "Johnson", "bob@email.com", "0729876543", "789 Beach Rd, Galle"},
                {"Alice", "Brown", "alice@email.com", "0734567890", "321 Hill St, Negombo"}
        };

        // Fixed: Use regular string
        String sql = "INSERT INTO customers(first_name, last_name, email, phone, address) VALUES(?,?,?,?,?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            for (String[] customer : customers) {
                pstmt.setString(1, customer[0]);
                pstmt.setString(2, customer[1]);
                pstmt.setString(3, customer[2]);
                pstmt.setString(4, customer[3]);
                pstmt.setString(5, customer[4]);
                pstmt.executeUpdate();
            }
        }
    }

    private static void generateEmployees(Connection conn) throws SQLException {
        // Fixed: Use regular string concatenation instead of text block
        String sql = "INSERT INTO employees(first_name, last_name, email, phone, role, username, password, branch_id) " +
                "VALUES(?,?,?,?,?,?,?,?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Add a clerk
            pstmt.setString(1, "Sarah");
            pstmt.setString(2, "Miller");
            pstmt.setString(3, "sarah@postoffice.com");
            pstmt.setString(4, "0741112233");
            pstmt.setString(5, "CLERK");
            pstmt.setString(6, "sarah");
            pstmt.setString(7, "password123");
            pstmt.setInt(8, 1);
            pstmt.executeUpdate();
        }
    }

    private static void generateParcels(Connection conn) throws SQLException {
        // Fixed: Use regular string concatenation instead of text block
        String sql = "INSERT INTO parcels(tracking_id, weight, sender_id, receiver_id, " +
                "sender_address, receiver_address, status, " +
                "postage_cost, employee_id, branch_id) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Sample parcel 1
            pstmt.setString(1, "PO-2024-1001");
            pstmt.setDouble(2, 2.5);
            pstmt.setInt(3, 1); // John Doe
            pstmt.setInt(4, 2); // Jane Smith
            pstmt.setString(5, "123 Main St, Colombo");
            pstmt.setString(6, "456 Park Ave, Kandy");
            pstmt.setString(7, "DELIVERED");
            pstmt.setDouble(8, 450.00);
            pstmt.setInt(9, 1);
            pstmt.setInt(10, 1);
            pstmt.executeUpdate();

            // Sample parcel 2
            pstmt.setString(1, "PO-2024-1002");
            pstmt.setDouble(2, 1.8);
            pstmt.setInt(3, 2); // Jane Smith
            pstmt.setInt(4, 3); // Bob Johnson
            pstmt.setString(5, "456 Park Ave, Kandy");
            pstmt.setString(6, "789 Beach Rd, Galle");
            pstmt.setString(7, "IN_TRANSIT");
            pstmt.setDouble(8, 320.00);
            pstmt.setInt(9, 1);
            pstmt.setInt(10, 1);
            pstmt.executeUpdate();

            // Sample parcel 3
            pstmt.setString(1, "PO-2024-1003");
            pstmt.setDouble(2, 5.0);
            pstmt.setInt(3, 3); // Bob Johnson
            pstmt.setInt(4, 4); // Alice Brown
            pstmt.setString(5, "789 Beach Rd, Galle");
            pstmt.setString(6, "321 Hill St, Negombo");
            pstmt.setString(7, "REGISTERED");
            pstmt.setDouble(8, 750.00);
            pstmt.setInt(9, 1);
            pstmt.setInt(10, 1);
            pstmt.executeUpdate();
        }
    }
}