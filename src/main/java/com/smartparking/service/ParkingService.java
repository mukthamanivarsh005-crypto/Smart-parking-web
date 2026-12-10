package com.smartparking.service;

import com.smartparking.model.DashboardStats;
import com.smartparking.model.ParkingSlot;
import com.smartparking.model.Vehicle;
import com.smartparking.repository.ParkingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ParkingService {
    private static final double RATE_PER_HOUR = 10.0;
    private final ParkingRepository repository;

    public ParkingService(ParkingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Vehicle registerVehicle(Vehicle vehicle) {
        vehicle.setVehicleNumber(vehicle.getVehicleNumber().trim().toUpperCase());
        vehicle.setOwnerName(vehicle.getOwnerName().trim());
        vehicle.setVehicleType(vehicle.getVehicleType().trim().toUpperCase());

        if (!vehicle.getVehicleType().equals("BIKE") &&
            !vehicle.getVehicleType().equals("CAR")) {
            throw new IllegalArgumentException("Vehicle type must be BIKE or CAR");
        }

        if (repository.parkedVehicleExists(vehicle.getVehicleNumber())) {
            throw new IllegalArgumentException("Vehicle is already parked");
        }

        String slot = repository.findAvailableSlot(vehicle.getVehicleType());
        if (slot == null) {
            throw new IllegalArgumentException("No available slot for " + vehicle.getVehicleType());
        }

        vehicle.setSlotNumber(slot);
        vehicle.setEntryTime(LocalDateTime.now());
        vehicle.setStatus("PARKED");
        vehicle.setParkingFee(0);

        repository.addVehicle(vehicle);

        if (repository.occupySlot(slot) != 1) {
            throw new IllegalStateException("Could not occupy parking slot");
        }

        return vehicle;
    }

    public List<ParkingSlot> getSlots() {
        return repository.getAllSlots();
    }

    public List<ParkingSlot> getAvailableSlots() {
        return repository.getAllSlots().stream()
                .filter(s -> "AVAILABLE".equals(s.getStatus()))
                .toList();
    }

    public Vehicle search(String number) {
        return repository.findParkedVehicle(number.trim().toUpperCase());
    }

    public List<Vehicle> getParkedVehicles() {
        return repository.getParkedVehicles();
    }

    @Transactional
    public Vehicle exitVehicle(String number) {
        Vehicle vehicle = search(number);
        if (vehicle == null) {
            throw new IllegalArgumentException("No currently parked vehicle found");
        }

        LocalDateTime exit = LocalDateTime.now();
        long minutes = Math.max(1, Duration.between(vehicle.getEntryTime(), exit).toMinutes());
        long hours = Math.max(1, (minutes + 59) / 60);
        double fee = hours * RATE_PER_HOUR;

        if (repository.completeExit(
                vehicle.getVehicleNumber(),
                Timestamp.valueOf(exit),
                fee) != 1) {
            throw new IllegalStateException("Could not complete vehicle exit");
        }

        repository.releaseSlot(vehicle.getSlotNumber());

        vehicle.setExitTime(exit);
        vehicle.setParkingFee(fee);
        vehicle.setStatus("EXITED");

        return vehicle;
    }

    public List<Vehicle> getHistory() {
        return repository.getHistory();
    }

    public DashboardStats getStats() {
        return repository.getStats();
    }
}
