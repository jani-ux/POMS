package com.postoffice.service;

import com.postoffice.database.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ReportService {

    public Map<String, Object> generateDailyReport(LocalDate date) {
        Map<String, Object> reportData = new HashMap<>();

        // Using regular String concatenation instead of text blocks
        String sql = "SELECT " +
                "    COUNT(*) as total_parcels, " +
                "    SUM(postage_cost) as total_revenue, " +
                "    SUM(CASE WHEN status = 'DELIVERED' THEN 1 ELSE 0 END) as delivered_parcels, " +
                "    SUM(CASE WHEN status = 'IN_TRANSIT' THEN 1 ELSE 0 END) as in_transit_parcels, " +
                "    SUM(CASE WHEN status = 'OUT_FOR_DELIVERY' THEN 1 ELSE 0 END) as out_for_delivery_parcels, " +
                "    (SELECT COUNT(*) FROM customers WHERE DATE(registered_date) = ?) as new_customers " +
                "FROM parcels " +
                "WHERE DATE(registered_date) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(date));
            pstmt.setDate(2, Date.valueOf(date));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                reportData.put("totalParcels", rs.getInt("total_parcels"));
                reportData.put("totalRevenue", rs.getDouble("total_revenue"));
                reportData.put("deliveredParcels", rs.getInt("delivered_parcels"));
                reportData.put("inTransitParcels", rs.getInt("in_transit_parcels"));
                reportData.put("outForDeliveryParcels", rs.getInt("out_for_delivery_parcels"));
                reportData.put("newCustomers", rs.getInt("new_customers"));
                reportData.put("date", date.toString());
            }

        } catch (SQLException e) {
            System.err.println("Error generating daily report: " + e.getMessage());
        }

        return reportData;
    }

    public Map<String, Object> generateWeeklyReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> reportData = new HashMap<>();

        String sql = "SELECT " +
                "    COUNT(*) as total_parcels, " +
                "    SUM(postage_cost) as total_revenue, " +
                "    AVG(daily_count) as avg_daily_parcels " +
                "FROM parcels, " +
                "    (SELECT COUNT(*) as daily_count " +
                "     FROM parcels " +
                "     WHERE DATE(registered_date) BETWEEN ? AND ? " +
                "     GROUP BY DATE(registered_date)) daily_counts " +
                "WHERE DATE(registered_date) BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            pstmt.setDate(3, Date.valueOf(startDate));
            pstmt.setDate(4, Date.valueOf(endDate));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                reportData.put("totalParcels", rs.getInt("total_parcels"));
                reportData.put("totalRevenue", rs.getDouble("total_revenue"));
                reportData.put("avgDailyParcels", rs.getDouble("avg_daily_parcels"));
                reportData.put("startDate", startDate.toString());
                reportData.put("endDate", endDate.toString());
            }

        } catch (SQLException e) {
            System.err.println("Error generating weekly report: " + e.getMessage());
        }
        return reportData;
    }

    public Map<String, Object> generateMonthlyReport(int year, int month) {
        Map<String, Object> reportData = new HashMap<>();

        String sql = "SELECT " +
                "    COUNT(*) as total_parcels, " +
                "    SUM(postage_cost) as total_revenue, " +
                "    b.branch_name as most_active_branch " +
                "FROM parcels p " +
                "LEFT JOIN branches b ON p.branch_id = b.branch_id " +
                "WHERE strftime('%Y', registered_date) = ? " +
                "  AND strftime('%m', registered_date) = ? " +
                "GROUP BY p.branch_id " +
                "ORDER BY COUNT(*) DESC " +
                "LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, String.valueOf(year));
            pstmt.setString(2, String.format("%02d", month));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                reportData.put("totalParcels", rs.getInt("total_parcels"));
                reportData.put("totalRevenue", rs.getDouble("total_revenue"));
                reportData.put("mostActiveBranch", rs.getString("most_active_branch"));
                reportData.put("month", month);
                reportData.put("year", year);
            }

        } catch (SQLException e) {
            System.err.println("Error generating monthly report: " + e.getMessage());
        }

        return reportData;
    }

    public Map<String, Object> getEmployeePerformance() {
        Map<String, Object> performanceData = new HashMap<>();

        String sql = "SELECT " +
                "    e.employee_id, " +
                "    e.first_name || ' ' || e.last_name as employee_name, " +
                "    COUNT(p.parcel_id) as parcels_handled, " +
                "    SUM(p.postage_cost) as revenue_generated " +
                "FROM employees e " +
                "LEFT JOIN parcels p ON e.employee_id = p.employee_id " +
                "GROUP BY e.employee_id " +
                "ORDER BY parcels_handled DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            Map<String, Integer> parcelsByEmployee = new HashMap<>();
            Map<String, Double> revenueByEmployee = new HashMap<>();

            while (rs.next()) {
                String employeeName = rs.getString("employee_name");
                parcelsByEmployee.put(employeeName, rs.getInt("parcels_handled"));
                revenueByEmployee.put(employeeName, rs.getDouble("revenue_generated"));
            }

            performanceData.put("parcelsByEmployee", parcelsByEmployee);
            performanceData.put("revenueByEmployee", revenueByEmployee);

        } catch (SQLException e) {
            System.err.println("Error getting employee performance: " + e.getMessage());
        }

        return performanceData;
    }

    public Map<String, Object> getParcelStatistics() {
        Map<String, Object> stats = new HashMap<>();

        String sql = "SELECT " +
                "    status, " +
                "    COUNT(*) as count, " +
                "    AVG(postage_cost) as avg_cost, " +
                "    AVG(weight) as avg_weight " +
                "FROM parcels " +
                "GROUP BY status";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            Map<String, Integer> statusCounts = new HashMap<>();
            Map<String, Double> avgCostByStatus = new HashMap<>();
            Map<String, Double> avgWeightByStatus = new HashMap<>();

            while (rs.next()) {
                String status = rs.getString("status");
                statusCounts.put(status, rs.getInt("count"));
                avgCostByStatus.put(status, rs.getDouble("avg_cost"));
                avgWeightByStatus.put(status, rs.getDouble("avg_weight"));
            }

            stats.put("statusCounts", statusCounts);
            stats.put("avgCostByStatus", avgCostByStatus);
            stats.put("avgWeightByStatus", avgWeightByStatus);

        } catch (SQLException e) {
            System.err.println("Error getting parcel statistics: " + e.getMessage());
        }

        return stats;
    }
}