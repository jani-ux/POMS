package com.postoffice.ui;

import com.postoffice.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class ReportFrame extends JPanel {
    private JTextArea reportArea;
    private ReportService reportService;
    private JTextField dateField;

    public ReportFrame() {
        reportService = new ReportService();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        // Top panel with controls
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JLabel dateLabel = new JLabel("Select Date:");
        dateField = new JTextField(LocalDate.now().toString(), 10);

        JButton dailyReportButton = new JButton("Daily Report");
        dailyReportButton.addActionListener(e -> generateDailyReport());

        JButton weeklyReportButton = new JButton("Weekly Report");
        weeklyReportButton.addActionListener(e -> generateWeeklyReport());

        JButton monthlyReportButton = new JButton("Monthly Report");
        monthlyReportButton.addActionListener(e -> generateMonthlyReport());

        JButton statisticsButton = new JButton("Parcel Statistics");
        statisticsButton.addActionListener(e -> showParcelStatistics());

        JButton performanceButton = new JButton("Employee Performance");
        performanceButton.addActionListener(e -> showEmployeePerformance());

        JButton printButton = new JButton("Print Report");
        printButton.addActionListener(e -> printReport());

        controlPanel.add(dateLabel);
        controlPanel.add(dateField);
        controlPanel.add(dailyReportButton);
        controlPanel.add(weeklyReportButton);
        controlPanel.add(monthlyReportButton);
        controlPanel.add(statisticsButton);
        controlPanel.add(performanceButton);
        controlPanel.add(printButton);

        // Report display area
        reportArea = new JTextArea(25, 80);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(reportArea);

        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void generateDailyReport() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            Map<String, Object> reportData = reportService.generateDailyReport(date);

            StringBuilder report = new StringBuilder();
            report.append("POST OFFICE DAILY REPORT\n");
            report.append("========================\n");
            report.append("Date: ").append(date).append("\n");
            report.append("Generated: ").append(LocalDate.now()).append("\n");
            report.append("======================================\n\n");

            report.append("SUMMARY STATISTICS\n");
            report.append("------------------\n");
            report.append(String.format("Total Parcels Registered: %d\n",
                    reportData.getOrDefault("totalParcels", 0)));
            report.append(String.format("Total Revenue: Rs. %.2f\n",
                    reportData.getOrDefault("totalRevenue", 0.0)));
            report.append(String.format("Parcels Delivered: %d\n",
                    reportData.getOrDefault("deliveredParcels", 0)));
            report.append(String.format("Parcels in Transit: %d\n",
                    reportData.getOrDefault("inTransitParcels", 0)));
            report.append(String.format("Parcels Out for Delivery: %d\n",
                    reportData.getOrDefault("outForDeliveryParcels", 0)));
            report.append(String.format("New Customers: %d\n",
                    reportData.getOrDefault("newCustomers", 0)));

            reportArea.setText(report.toString());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format. Use YYYY-MM-DD",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateWeeklyReport() {
        try {
            LocalDate endDate = LocalDate.parse(dateField.getText().trim());
            LocalDate startDate = endDate.minusDays(6); // Last 7 days

            Map<String, Object> reportData = reportService.generateWeeklyReport(startDate, endDate);

            StringBuilder report = new StringBuilder();
            report.append("POST OFFICE WEEKLY REPORT\n");
            report.append("=========================\n");
            report.append("Period: ").append(startDate).append(" to ").append(endDate).append("\n");
            report.append("Generated: ").append(LocalDate.now()).append("\n");
            report.append("======================================\n\n");

            report.append("WEEKLY SUMMARY\n");
            report.append("--------------\n");
            report.append(String.format("Total Parcels: %d\n",
                    reportData.getOrDefault("totalParcels", 0)));
            report.append(String.format("Total Revenue: Rs. %.2f\n",
                    reportData.getOrDefault("totalRevenue", 0.0)));
            report.append(String.format("Average Daily Parcels: %.1f\n",
                    reportData.getOrDefault("avgDailyParcels", 0.0)));

            reportArea.setText(report.toString());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format. Use YYYY-MM-DD",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateMonthlyReport() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            int year = date.getYear();
            int month = date.getMonthValue();

            Map<String, Object> reportData = reportService.generateMonthlyReport(year, month);

            StringBuilder report = new StringBuilder();
            report.append("POST OFFICE MONTHLY REPORT\n");
            report.append("==========================\n");
            report.append("Month: ").append(date.getMonth()).append(" ").append(year).append("\n");
            report.append("Generated: ").append(LocalDate.now()).append("\n");
            report.append("======================================\n\n");

            report.append("MONTHLY PERFORMANCE\n");
            report.append("-------------------\n");
            report.append(String.format("Total Parcels Handled: %d\n",
                    reportData.getOrDefault("totalParcels", 0)));
            report.append(String.format("Total Revenue: Rs. %.2f\n",
                    reportData.getOrDefault("totalRevenue", 0.0)));
            report.append(String.format("Most Active Branch: %s\n",
                    reportData.getOrDefault("mostActiveBranch", "N/A")));

            reportArea.setText(report.toString());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format. Use YYYY-MM-DD",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showParcelStatistics() {
        Map<String, Object> stats = reportService.getParcelStatistics();

        @SuppressWarnings("unchecked")
        Map<String, Integer> statusCounts = (Map<String, Integer>) stats.get("statusCounts");
        @SuppressWarnings("unchecked")
        Map<String, Double> avgCostByStatus = (Map<String, Double>) stats.get("avgCostByStatus");
        @SuppressWarnings("unchecked")
        Map<String, Double> avgWeightByStatus = (Map<String, Double>) stats.get("avgWeightByStatus");

        StringBuilder report = new StringBuilder();
        report.append("PARCEL STATISTICS REPORT\n");
        report.append("========================\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("======================================\n\n");

        report.append("STATUS DISTRIBUTION\n");
        report.append("-------------------\n");
        report.append(String.format("%-20s %-10s %-12s %-10s\n",
                "Status", "Count", "Avg Cost", "Avg Weight"));
        report.append(String.format("%-20s %-10s %-12s %-10s\n",
                "------", "-----", "--------", "---------"));

        int totalParcels = 0;
        double totalRevenue = 0;

        if (statusCounts != null) {
            for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
                String status = entry.getKey();
                int count = entry.getValue();
                double avgCost = avgCostByStatus.getOrDefault(status, 0.0);
                double avgWeight = avgWeightByStatus.getOrDefault(status, 0.0);

                report.append(String.format("%-20s %-10d Rs. %-8.2f %-8.2f kg\n",
                        status, count, avgCost, avgWeight));

                totalParcels += count;
                totalRevenue += count * avgCost;
            }
        }

        report.append("\nSUMMARY\n");
        report.append("-------\n");
        report.append(String.format("Total Parcels: %d\n", totalParcels));
        report.append(String.format("Estimated Total Revenue: Rs. %.2f\n", totalRevenue));

        reportArea.setText(report.toString());
    }

    private void showEmployeePerformance() {
        Map<String, Object> performance = reportService.getEmployeePerformance();

        @SuppressWarnings("unchecked")
        Map<String, Integer> parcelsByEmployee = (Map<String, Integer>) performance.get("parcelsByEmployee");
        @SuppressWarnings("unchecked")
        Map<String, Double> revenueByEmployee = (Map<String, Double>) performance.get("revenueByEmployee");

        StringBuilder report = new StringBuilder();
        report.append("EMPLOYEE PERFORMANCE REPORT\n");
        report.append("===========================\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("======================================\n\n");

        report.append("PERFORMANCE METRICS\n");
        report.append("-------------------\n");
        report.append(String.format("%-25s %-15s %-15s\n",
                "Employee", "Parcels Handled", "Revenue Generated"));
        report.append(String.format("%-25s %-15s %-15s\n",
                "--------", "--------------", "----------------"));

        if (parcelsByEmployee != null) {
            for (Map.Entry<String, Integer> entry : parcelsByEmployee.entrySet()) {
                String employee = entry.getKey();
                int parcels = entry.getValue();
                double revenue = revenueByEmployee.getOrDefault(employee, 0.0);

                report.append(String.format("%-25s %-15d Rs. %-10.2f\n",
                        employee, parcels, revenue));
            }
        }

        reportArea.setText(report.toString());
    }

    private void printReport() {
        if (reportArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No report to print! Generate a report first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean complete = reportArea.print();
            if (complete) {
                JOptionPane.showMessageDialog(this,
                        "Report sent to printer successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Printing cancelled",
                        "Information",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error printing report: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}