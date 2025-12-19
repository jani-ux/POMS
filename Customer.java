package com.postoffice.model;

import java.time.LocalDateTime;

public class Customer extends Person {
    private String address;
    private LocalDateTime registeredDate;

    public Customer() {
        super();
    }

    public Customer(String firstName, String lastName, String email, String phone, String address) {
        super(firstName, lastName, email, phone);
        this.address = address;
        this.registeredDate = LocalDateTime.now();
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDateTime getRegisteredDate() { return registeredDate; }
    public void setRegisteredDate(LocalDateTime registeredDate) { this.registeredDate = registeredDate; }
}