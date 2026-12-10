package com.smartparking.model;

public class ParkingSlot {
    private int id;
    private String slotNumber;
    private String vehicleType;
    private String status;

    public ParkingSlot() {}

    public ParkingSlot(int id, String slotNumber, String vehicleType, String status) {
        this.id = id;
        this.slotNumber = slotNumber;
        this.vehicleType = vehicleType;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSlotNumber() { return slotNumber; }
    public void setSlotNumber(String slotNumber) { this.slotNumber = slotNumber; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
