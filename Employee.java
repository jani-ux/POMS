package com.postoffice.model;

public class Employee extends Person {
    private String role;
    private String username;
    private String password;
    private int branchId;

    public Employee() {
        super();
    }

    public Employee(String firstName, String lastName, String email, String phone,
                    String role, String username, String password, int branchId) {
        super(firstName, lastName, email, phone);
        this.role = role;
        this.username = username;
        this.password = password;
        this.branchId = branchId;
    }

    // Getters and setters
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getBranchId() { return branchId; }
    public void setBranchId(int branchId) { this.branchId = branchId; }
}