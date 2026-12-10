package com.smartparking.model;

public class DashboardStats {
    private int totalSlots;
    private int availableSlots;
    private int occupiedSlots;
    private int parkedVehicles;

    public DashboardStats(int totalSlots, int availableSlots, int occupiedSlots, int parkedVehicles) {
        this.totalSlots = totalSlots;
        this.availableSlots = availableSlots;
        this.occupiedSlots = occupiedSlots;
        this.parkedVehicles = parkedVehicles;
    }

    public int getTotalSlots() { return totalSlots; }
    public int getAvailableSlots() { return availableSlots; }
    public int getOccupiedSlots() { return occupiedSlots; }
    public int getParkedVehicles() { return parkedVehicles; }
}
