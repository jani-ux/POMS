package com.postoffice.model;

import java.time.LocalDateTime;

public class Parcel {
    private int id;
    private String trackingId;
    private double weight;
    private String dimensions;
    private int senderId;
    private int receiverId;
    private String senderAddress;
    private String receiverAddress;
    private String status;
    private double postageCost;
    private LocalDateTime registeredDate;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime actualDelivery;
    private int employeeId;
    private int branchId;

    // Status constants
    public static final String REGISTERED = "REGISTERED";
    public static final String IN_TRANSIT = "IN_TRANSIT";
    public static final String OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY";
    public static final String DELIVERED = "DELIVERED";
    public static final String RETURNED = "RETURNED";

    public Parcel() {}

    public Parcel(String trackingId, double weight, int senderId, int receiverId,
                  String senderAddress, String receiverAddress, double postageCost) {
        this.trackingId = trackingId;
        this.weight = weight;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.senderAddress = senderAddress;
        this.receiverAddress = receiverAddress;
        this.status = REGISTERED;
        this.postageCost = postageCost;
        this.registeredDate = LocalDateTime.now();
    }

    // Getters and setters for all fields
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }

    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }

    public int getReceiverId() { return receiverId; }
    public void setReceiverId(int receiverId) { this.receiverId = receiverId; }

    public String getSenderAddress() { return senderAddress; }
    public void setSenderAddress(String senderAddress) { this.senderAddress = senderAddress; }

    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getPostageCost() { return postageCost; }
    public void setPostageCost(double postageCost) { this.postageCost = postageCost; }

    public LocalDateTime getRegisteredDate() { return registeredDate; }
    public void setRegisteredDate(LocalDateTime registeredDate) { this.registeredDate = registeredDate; }

    public LocalDateTime getEstimatedDelivery() { return estimatedDelivery; }
    public void setEstimatedDelivery(LocalDateTime estimatedDelivery) { this.estimatedDelivery = estimatedDelivery; }

    public LocalDateTime getActualDelivery() { return actualDelivery; }
    public void setActualDelivery(LocalDateTime actualDelivery) { this.actualDelivery = actualDelivery; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public int getBranchId() { return branchId; }
    public void setBranchId(int branchId) { this.branchId = branchId; }
}