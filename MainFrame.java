package com.postoffice.ui;

import com.postoffice.model.Employee;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private Employee currentEmployee;
    private JTabbedPane tabbedPane;

    public MainFrame(Employee employee) {
        this.currentEmployee = employee;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Post Office Management System - Welcome " + currentEmployee.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Menu Bar
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        // Add user info to menu bar
        menuBar.add(Box.createHorizontalGlue());
        JLabel userLabel = new JLabel("Logged in as: " + currentEmployee.getFullName() +
                " (" + currentEmployee.getRole() + ")");
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        menuBar.add(userLabel);

        setJMenuBar(menuBar);

        // Main content area with tabs
        tabbedPane = new JTabbedPane();

        // Add tabs based on user role
        if ("ADMIN".equals(currentEmployee.getRole())) {
            tabbedPane.addTab("Dashboard", new DashboardPanel());
            tabbedPane.addTab("Manage Parcels", new ParcelFrame());
            tabbedPane.addTab("Manage Customers", new CustomerFrame());
            tabbedPane.addTab("Manage Employees", new EmployeeFrame());
            tabbedPane.addTab("Reports", new ReportFrame());
        } else {
            tabbedPane.addTab("Dashboard", new DashboardPanel());
            tabbedPane.addTab("Parcels", new ParcelFrame());
            tabbedPane.addTab("Customers", new CustomerFrame());
            tabbedPane.addTab("Reports", new ReportFrame());
        }

        add(tabbedPane);
    }

    private void showAboutDialog() {
        // FIXED LINE 69: Replace text block with regular string concatenation
        String aboutMessage = "Post Office Management System\n" +
                "Version 1.0\n\n" +
                "Developed by:\n" +
                "- MTJPK APPUHAMI (Project Lead / Backend Developer)\n" +
                "- SPNN SATHSARANI (Frontend Developer)\n" +
                "- DDDP CHANDRASEKARA (Database Developer)\n\n" +
                "CMIS 2113 - Object-Oriented Programming Mini Project";

        JOptionPane.showMessageDialog(this, aboutMessage, "About", JOptionPane.INFORMATION_MESSAGE);
    }
}

// Dashboard Panel
class DashboardPanel extends JPanel {
    public DashboardPanel() {
        setLayout(new BorderLayout());

        JLabel welcomeLabel = new JLabel("Welcome to Post Office Management System", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Russo One", Font.BOLD, 24));


        JTextArea dashboardText = new JTextArea();
        dashboardText.setEditable(false);
        dashboardText.setFont(new Font("Arial Black", Font.BOLD, 14));


        // Also fix text block in dashboardText if needed
        dashboardText.setText("Quick Statistics:\n\n" +
                "• Register new parcels\n" +
                "• Track parcel status\n" +
                "• Manage customer information\n" +
                "• Generate reports\n" +
                "• Process transactions\n\n" +
                "Use the tabs above to navigate through different modules.");

        add(welcomeLabel, BorderLayout.NORTH);
        add(new JScrollPane(dashboardText), BorderLayout.CENTER);
    }
}