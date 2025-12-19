package com.postoffice.ui;

import com.postoffice.model.Customer;
import com.postoffice.service.CustomerService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerFrame extends JPanel {
    private final CustomerService customerService;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public CustomerFrame() {
        customerService = new CustomerService();
        initializeUI();
        loadCustomers();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        // Top panel with buttons and search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        JPanel buttonPanel = getButtonPanel();

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchCustomers());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadCustomers());

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "First Name", "Last Name", "Email", "Phone", "Address", "Registered Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(customerTable);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel getButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Customer");
        addButton.addActionListener(e -> showAddCustomerDialog());
        JButton editButton = new JButton("Edit Customer");
        editButton.addActionListener(e -> showEditCustomerDialog());
        JButton deleteButton = new JButton("Delete Customer");
        deleteButton.addActionListener(e -> deleteCustomer());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        return buttonPanel;
    }

    private void loadCustomers() {
        tableModel.setRowCount(0);
        List<Customer> customers = customerService.getAllCustomers();

        for (Customer customer : customers) {
            Object[] row = {
                    customer.getId(),
                    customer.getFirstName(),
                    customer.getLastName(),
                    customer.getEmail(),
                    customer.getPhone(),
                    customer.getAddress(),
                    customer.getRegisteredDate()
            };
            tableModel.addRow(row);
        }
    }

    private void searchCustomers() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadCustomers();
            return;
        }

        tableModel.setRowCount(0);
        List<Customer> customers = customerService.searchCustomers(searchTerm);

        for (Customer customer : customers) {
            Object[] row = {
                    customer.getId(),
                    customer.getFirstName(),
                    customer.getLastName(),
                    customer.getEmail(),
                    customer.getPhone(),
                    customer.getAddress(),
                    customer.getRegisteredDate()
            };
            tableModel.addRow(row);
        }
    }

    private void showAddCustomerDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Customer", true);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();

        dialog.add(new JLabel("First Name:"));
        dialog.add(firstNameField);
        dialog.add(new JLabel("Last Name:"));
        dialog.add(lastNameField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        dialog.add(new JLabel("Phone:"));
        dialog.add(phoneField);
        dialog.add(new JLabel("Address:"));
        dialog.add(addressField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            if (validateCustomerInput(firstNameField, lastNameField, phoneField, addressField)) {
                Customer customer = new Customer(
                        firstNameField.getText().trim(),
                        lastNameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        addressField.getText().trim()
                );

                if (customerService.addCustomer(customer)) {
                    JOptionPane.showMessageDialog(dialog, "Customer added successfully!");
                    loadCustomers();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add customer!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(new JLabel()); // Empty cell
        dialog.add(buttonPanel);

        dialog.setVisible(true);
    }

    private void showEditCustomerDialog() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to edit", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int customerId = (int) tableModel.getValueAt(selectedRow, 0);
        Customer customer = customerService.getCustomerById(customerId);

        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Customer not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Similar to add dialog but with pre-filled fields
        // Implementation similar to showAddCustomerDialog but with existing data
        JOptionPane.showMessageDialog(this, "Edit functionality to be implemented");
    }

    private void deleteCustomer() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        tableModel.getValueAt(selectedRow, 0);
        String customerName = tableModel.getValueAt(selectedRow, 1) + " " + tableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete customer: " + customerName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Implement delete functionality
            JOptionPane.showMessageDialog(this, "Delete functionality to be implemented");
        }
    }

    private boolean validateCustomerInput(JTextField firstName, JTextField lastName,
                                          JTextField phone, JTextField address) {
        if (firstName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "First name is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (lastName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Last name is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (phone.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone number is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (address.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Address is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}