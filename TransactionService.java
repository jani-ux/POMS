package com.postoffice.service;

import com.postoffice.database.DatabaseConnection;
import com.postoffice.model.Transaction;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    public boolean addTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions(parcel_id, amount, payment_method, employee_id) VALUES(?,?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, transaction.getParcelId());
            pstmt.setDouble(2, transaction.getAmount());
            pstmt.setString(3, transaction.getPaymentMethod());
            pstmt.setInt(4, transaction.getEmployeeId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error adding transaction: " + e.getMessage());
            return false;
        }
    }

    public List<Transaction> getTransactionsByDate(LocalDate date) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE DATE(payment_date) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error getting transactions: " + e.getMessage());
        }
        return transactions;
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getInt("transaction_id"));
        transaction.setParcelId(rs.getInt("parcel_id"));
        transaction.setAmount(rs.getDouble("amount"));
        transaction.setPaymentMethod(rs.getString("payment_method"));
        transaction.setPaymentDate(rs.getTimestamp("payment_date").toLocalDateTime());
        transaction.setEmployeeId(rs.getInt("employee_id"));
        return transaction;
    }
}