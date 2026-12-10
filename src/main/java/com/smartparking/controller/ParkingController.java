package com.smartparking.controller;

import com.smartparking.model.DashboardStats;
import com.smartparking.model.ParkingSlot;
import com.smartparking.model.Vehicle;
import com.smartparking.service.ParkingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ParkingController {
    private final ParkingService service;

    public ParkingController(ParkingService service) {
        this.service = service;
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        return service.getStats();
    }

    @GetMapping("/slots")
    public List<ParkingSlot> slots() {
        return service.getSlots();
    }

    @GetMapping("/slots/available")
    public List<ParkingSlot> availableSlots() {
        return service.getAvailableSlots();
    }

    @GetMapping("/vehicles/parked")
    public List<Vehicle> parkedVehicles() {
        return service.getParkedVehicles();
    }

    @GetMapping("/vehicles/history")
    public List<Vehicle> history() {
        return service.getHistory();
    }

    @GetMapping("/vehicles/search")
    public Vehicle search(@RequestParam String number) {
        Vehicle vehicle = service.search(number);
        if (vehicle == null) {
            throw new VehicleNotFoundException("Vehicle not found");
        }
        return vehicle;
    }

    @PostMapping("/vehicles")
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle register(@Valid @RequestBody VehicleRequest request) {
        Vehicle vehicle = new Vehicle(
                request.vehicleNumber(),
                request.ownerName(),
                request.vehicleType());
        return service.registerVehicle(vehicle);
    }

    @PostMapping("/vehicles/exit")
    public Vehicle exit(@RequestParam String number) {
        return service.exitVehicle(number);
    }

    public record VehicleRequest(
            @NotBlank String vehicleNumber,
            @NotBlank String ownerName,
            @NotBlank String vehicleType) {}

    @ResponseStatus(HttpStatus.NOT_FOUND)
    private static class VehicleNotFoundException extends RuntimeException {
        VehicleNotFoundException(String message) { super(message); }
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleBadRequest(RuntimeException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(VehicleNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(VehicleNotFoundException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    public record ErrorResponse(String message) {}
}
