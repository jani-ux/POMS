package com.postoffice.ui;

import com.postoffice.model.Parcel;
import com.postoffice.service.ParcelService;
import com.postoffice.service.CustomerService;
import com.postoffice.model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ParcelFrame extends JPanel {
    private ParcelService parcelService;
    private CustomerService customerService;
    private JTable parcelTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> statusFilter;

    public ParcelFrame() {
        parcelService = new ParcelService();
        customerService = new CustomerService();
        initializeUI();
        loadParcels();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Parcel");
        addButton.addActionListener(e -> showAddParcelDialog());
        JButton updateStatusButton = new JButton("Update Status");
        updateStatusButton.addActionListener(e -> updateParcelStatus());
        JButton trackButton = new JButton("Track Parcel");
        trackButton.addActionListener(e -> trackParcel());

        buttonPanel.add(addButton);
        buttonPanel.add(updateStatusButton);
        buttonPanel.add(trackButton);

        // Filter and search panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusFilter = new JComboBox<>(new String[]{"All", "REGISTERED", "IN_TRANSIT", "OUT_FOR_DELIVERY", "DELIVERED", "RETURNED"});
        statusFilter.addActionListener(e -> filterByStatus());

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchParcels());
        JButton refreshButton = new JButton("Refresh All");
        refreshButton.addActionListener(e -> loadParcels());

        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilter);
        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(refreshButton);

        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Tracking ID", "Sender", "Receiver", "Status", "Weight", "Cost", "Registered Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        parcelTable = new JTable(tableModel);
        parcelTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(parcelTable);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadParcels() {
        tableModel.setRowCount(0);
        List<Parcel> parcels = parcelService.getAllParcels();

        for (Parcel parcel : parcels) {
            Customer sender = customerService.getCustomerById(parcel.getSenderId());
            Customer receiver = customerService.getCustomerById(parcel.getReceiverId());

            Object[] row = {
                    parcel.getId(),
                    parcel.getTrackingId(),
                    sender != null ? sender.getFullName() : "Unknown",
                    receiver != null ? receiver.getFullName() : "Unknown",
                    parcel.getStatus(),
                    parcel.getWeight() + " kg",
                    "Rs. " + parcel.getPostageCost(),
                    parcel.getRegisteredDate()
            };
            tableModel.addRow(row);
        }
    }

    private void filterByStatus() {
        String status = (String) statusFilter.getSelectedItem();
        if ("All".equals(status)) {
            loadParcels();
            return;
        }

        // Implement status filtering
        JOptionPane.showMessageDialog(this, "Status filter to be implemented");
    }

    private void searchParcels() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadParcels();
            return;
        }

        tableModel.setRowCount(0);
        List<Parcel> parcels = parcelService.searchParcels(searchTerm);

        for (Parcel parcel : parcels) {
            Customer sender = customerService.getCustomerById(parcel.getSenderId());
            Customer receiver = customerService.getCustomerById(parcel.getReceiverId());

            Object[] row = {
                    parcel.getId(),
                    parcel.getTrackingId(),
                    sender != null ? sender.getFullName() : "Unknown",
                    receiver != null ? receiver.getFullName() : "Unknown",
                    parcel.getStatus(),
                    parcel.getWeight() + " kg",
                    "Rs. " + parcel.getPostageCost(),
                    parcel.getRegisteredDate()
            };
            tableModel.addRow(row);
        }
    }

    private void showAddParcelDialog() {
        JOptionPane.showMessageDialog(this, "Add parcel functionality to be implemented");
    }

    private void updateParcelStatus() {
        int selectedRow = parcelTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a parcel", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String trackingId = (String) tableModel.getValueAt(selectedRow, 1);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 4);

        String[] statusOptions = {"REGISTERED", "IN_TRANSIT", "OUT_FOR_DELIVERY", "DELIVERED", "RETURNED"};
        String newStatus = (String) JOptionPane.showInputDialog(this,
                "Update status for parcel: " + trackingId + "\nCurrent status: " + currentStatus,
                "Update Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statusOptions,
                currentStatus);

        if (newStatus != null && !newStatus.equals(currentStatus)) {
            if (parcelService.updateParcelStatus(trackingId, newStatus)) {
                JOptionPane.showMessageDialog(this, "Status updated successfully!");
                loadParcels();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update status!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void trackParcel() {
        String trackingId = JOptionPane.showInputDialog(this, "Enter Tracking ID:");
        if (trackingId != null && !trackingId.trim().isEmpty()) {
            Parcel parcel = parcelService.getParcelByTrackingId(trackingId.trim());
            if (parcel != null) {
                Customer sender = customerService.getCustomerById(parcel.getSenderId());
                Customer receiver = customerService.getCustomerById(parcel.getReceiverId());

                String message = "Parcel Tracking Information:\n\n" +
                        "Tracking ID: " + parcel.getTrackingId() + "\n" +
                        "Status: " + parcel.getStatus() + "\n\n" +
                        "Sender: " + (sender != null ? sender.getFullName() : "Unknown") + "\n" +
                        "Sender Address: " + parcel.getSenderAddress() + "\n\n" +
                        "Receiver: " + (receiver != null ? receiver.getFullName() : "Unknown") + "\n" +
                        "Receiver Address: " + parcel.getReceiverAddress() + "\n\n" +
                        "Weight: " + String.format("%.2f", parcel.getWeight()) + " kg\n" +
                        "Postage Cost: Rs. " + String.format("%.2f", parcel.getPostageCost()) + "\n" +
                        "Registered Date: " + parcel.getRegisteredDate();

                JOptionPane.showMessageDialog(this, message, "Tracking Information", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Parcel not found with tracking ID: " + trackingId,
                        "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}