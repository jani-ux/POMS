package com.postoffice;

import com.postoffice.database.DatabaseConnection;
import com.postoffice.database.DatabaseInitializer;
import com.postoffice.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("🚀 Starting Post Office Management System");
        System.out.println("==========================================");

        try {
            // 1. Test database connection
            DatabaseConnection.testConnection();

            // 2. Check/create tables (only if needed)
            DatabaseInitializer.checkAndCreateTables();

            // 3. Start GUI
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                System.out.println("✅ Application GUI started");
            });

        } catch (Exception e) {
            System.err.println("❌ Startup failed: " + e.getMessage());
            e.printStackTrace();

            JOptionPane.showMessageDialog(null,
                    "Application failed to start:\n" + e.getMessage() +
                            "\n\nPlease check:\n1. Database file exists\n2. Correct path in DatabaseConnection.java",
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}