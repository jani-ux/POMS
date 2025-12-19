package com.postoffice.ui;

import com.postoffice.model.Employee;
import com.postoffice.service.EmployeeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EmployeeFrame extends JPanel {
    private final EmployeeService employeeService;
    private DefaultTableModel tableModel;

    public EmployeeFrame() {
        employeeService = new EmployeeService();
        initializeUI();
        loadEmployees();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        // Top panel with buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Employee");
        addButton.addActionListener(e -> showAddEmployeeDialog());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadEmployees());

        topPanel.add(addButton);
        topPanel.add(refreshButton);

        // Table
        String[] columns = {"ID", "First Name", "Last Name", "Email", "Phone", "Role", "Username", "Branch ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(employeeTable);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadEmployees() {
        tableModel.setRowCount(0);
        List<Employee> employees = employeeService.getAllEmployees();

        for (Employee employee : employees) {
            Object[] row = {
                    employee.getId(),
                    employee.getFirstName(),
                    employee.getLastName(),
                    employee.getEmail(),
                    employee.getPhone(),
                    employee.getRole(),
                    employee.getUsername(),
                    employee.getBranchId()
            };
            tableModel.addRow(row);
        }
    }

    private void showAddEmployeeDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Employee", true);
        dialog.setLayout(new GridLayout(9, 2, 10, 10));
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField roleField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField branchIdField = new JTextField("1"); // Default to main branch

        dialog.add(new JLabel("First Name:"));
        dialog.add(firstNameField);
        dialog.add(new JLabel("Last Name:"));
        dialog.add(lastNameField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        dialog.add(new JLabel("Phone:"));
        dialog.add(phoneField);
        dialog.add(new JLabel("Role (ADMIN/CLERK):"));
        dialog.add(roleField);
        dialog.add(new JLabel("Username:"));
        dialog.add(usernameField);
        dialog.add(new JLabel("Password:"));
        dialog.add(passwordField);
        dialog.add(new JLabel("Branch ID:"));
        dialog.add(branchIdField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            if (validateEmployeeInput(firstNameField, lastNameField, emailField, phoneField,
                    roleField, usernameField, passwordField, branchIdField)) {
                try {
                    Employee employee = new Employee(
                            firstNameField.getText().trim(),
                            lastNameField.getText().trim(),
                            emailField.getText().trim(),
                            phoneField.getText().trim(),
                            roleField.getText().trim().toUpperCase(),
                            usernameField.getText().trim(),
                            new String(passwordField.getPassword()),
                            Integer.parseInt(branchIdField.getText().trim())
                    );

                    if (employeeService.addEmployee(employee)) {
                        JOptionPane.showMessageDialog(dialog, "Employee added successfully!");
                        loadEmployees();
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Failed to add employee!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Branch ID must be a number!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(new JLabel());
        dialog.add(buttonPanel);

        dialog.setVisible(true);
    }

    private boolean validateEmployeeInput(JTextField firstName, JTextField lastName,
                                          JTextField email, JTextField phone,
                                          JTextField role, JTextField username,
                                          JPasswordField password, JTextField branchId) {
        if (firstName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "First name is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (lastName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Last name is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (email.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (phone.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone number is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (role.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Role is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (username.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (password.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "Password is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (branchId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Branch ID is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}