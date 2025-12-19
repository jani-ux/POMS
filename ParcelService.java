package com.postoffice.service;

import com.postoffice.database.DatabaseConnection;
import com.postoffice.model.Parcel;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParcelService {

    public boolean addParcel(Parcel parcel) {
        String sql = "INSERT INTO parcels(tracking_id, weight, dimensions, sender_id, receiver_id, " +
                "sender_address, receiver_address, status, postage_cost, employee_id, branch_id) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, parcel.getTrackingId());
            pstmt.setDouble(2, parcel.getWeight());
            pstmt.setString(3, parcel.getDimensions());
            pstmt.setInt(4, parcel.getSenderId());
            pstmt.setInt(5, parcel.getReceiverId());
            pstmt.setString(6, parcel.getSenderAddress());
            pstmt.setString(7, parcel.getReceiverAddress());
            pstmt.setString(8, parcel.getStatus());
            pstmt.setDouble(9, parcel.getPostageCost());
            pstmt.setInt(10, parcel.getEmployeeId());
            pstmt.setInt(11, parcel.getBranchId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error adding parcel: " + e.getMessage());
            return false;
        }
    }

    public Parcel getParcelByTrackingId(String trackingId) {
        String sql = "SELECT * FROM parcels WHERE tracking_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, trackingId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToParcel(rs);  // This should work now
            }

        } catch (SQLException e) {
            System.err.println("Error getting parcel: " + e.getMessage());
        }
        return null;
    }

    public List<Parcel> searchParcels(String searchTerm) {
        List<Parcel> parcels = new ArrayList<>();
        // Using String concatenation for Java 11 compatibility
        String sql = "SELECT p.* FROM parcels p " +
                "JOIN customers s ON p.sender_id = s.customer_id " +
                "JOIN customers r ON p.receiver_id = r.customer_id " +
                "WHERE p.tracking_id LIKE ? " +
                "   OR s.first_name LIKE ? " +
                "   OR s.last_name LIKE ? " +
                "   OR r.first_name LIKE ? " +
                "   OR r.last_name LIKE ? " +
                "   OR s.phone LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + searchTerm + "%";
            for (int i = 1; i <= 6; i++) {
                pstmt.setString(i, searchPattern);
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                parcels.add(mapResultSetToParcel(rs));  // This should work now
            }

        } catch (SQLException e) {
            System.err.println("Error searching parcels: " + e.getMessage());
        }
        return parcels;
    }

    public boolean updateParcelStatus(String trackingId, String status) {
        String sql = "UPDATE parcels SET status = ? WHERE tracking_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setString(2, trackingId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating parcel status: " + e.getMessage());
            return false;
        }
    }

    public List<Parcel> getAllParcels() {
        List<Parcel> parcels = new ArrayList<>();
        String sql = "SELECT * FROM parcels ORDER BY registered_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                parcels.add(mapResultSetToParcel(rs));  // This should work now
            }

        } catch (SQLException e) {
            System.err.println("Error getting all parcels: " + e.getMessage());
        }
        return parcels;
    }

    // FIX: Make sure this method exists and is spelled correctly
    private Parcel mapResultSetToParcel(ResultSet rs) throws SQLException {
        Parcel parcel = new Parcel();
        parcel.setId(rs.getInt("parcel_id"));
        parcel.setTrackingId(rs.getString("tracking_id"));
        parcel.setWeight(rs.getDouble("weight"));
        parcel.setDimensions(rs.getString("dimensions"));
        parcel.setSenderId(rs.getInt("sender_id"));
        parcel.setReceiverId(rs.getInt("receiver_id"));
        parcel.setSenderAddress(rs.getString("sender_address"));
        parcel.setReceiverAddress(rs.getString("receiver_address"));
        parcel.setStatus(rs.getString("status"));
        parcel.setPostageCost(rs.getDouble("postage_cost"));

        // Convert Timestamp to LocalDateTime
        Timestamp registeredTimestamp = rs.getTimestamp("registered_date");
        if (registeredTimestamp != null) {
            parcel.setRegisteredDate(registeredTimestamp.toLocalDateTime());
        }

        Timestamp estDelivery = rs.getTimestamp("estimated_delivery");
        if (estDelivery != null) {
            parcel.setEstimatedDelivery(estDelivery.toLocalDateTime());
        }

        Timestamp actDelivery = rs.getTimestamp("actual_delivery");
        if (actDelivery != null) {
            parcel.setActualDelivery(actDelivery.toLocalDateTime());
        }

        parcel.setEmployeeId(rs.getInt("employee_id"));
        parcel.setBranchId(rs.getInt("branch_id"));

        return parcel;
    }

    public String generateTrackingId() {
        // Generate a unique tracking ID (e.g., PO-2024-001234)
        String prefix = "PO";

        // Use LocalDate for Java 8+, or Calendar for Java 7
        int year = LocalDate.now().getYear();

        int randomNum = (int) (Math.random() * 9000) + 1000;
        return String.format("%s-%d-%04d", prefix, year, randomNum);
    }
}