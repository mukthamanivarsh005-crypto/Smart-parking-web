package com.smartparking.repository;

import com.smartparking.model.DashboardStats;
import com.smartparking.model.ParkingSlot;
import com.smartparking.model.Vehicle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class ParkingRepository {
    private final JdbcTemplate jdbc;

    public ParkingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public String findAvailableSlot(String type) {
        List<String> result = jdbc.query(
                "SELECT slot_number FROM parking_slots WHERE vehicle_type=? AND status='AVAILABLE' ORDER BY id LIMIT 1",
                (rs, rowNum) -> rs.getString("slot_number"), type);
        return result.isEmpty() ? null : result.get(0);
    }

    public boolean parkedVehicleExists(String number) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM vehicles WHERE vehicle_number=? AND status='PARKED'",
                Integer.class, number);
        return count != null && count > 0;
    }

    public int addVehicle(Vehicle v) {
        return jdbc.update("""
                INSERT INTO vehicles
                (vehicle_number, owner_name, vehicle_type, slot_number, entry_time, status, parking_fee)
                VALUES (?, ?, ?, ?, ?, 'PARKED', 0)
                """,
                v.getVehicleNumber(), v.getOwnerName(), v.getVehicleType(),
                v.getSlotNumber(), Timestamp.valueOf(v.getEntryTime()));
    }

    public int occupySlot(String slot) {
        return jdbc.update(
                "UPDATE parking_slots SET status='OCCUPIED' WHERE slot_number=? AND status='AVAILABLE'",
                slot);
    }

    public int releaseSlot(String slot) {
        return jdbc.update(
                "UPDATE parking_slots SET status='AVAILABLE' WHERE slot_number=?",
                slot);
    }

    public Vehicle findParkedVehicle(String number) {
        List<Vehicle> result = jdbc.query("""
                SELECT * FROM vehicles
                WHERE vehicle_number=? AND status='PARKED'
                """, vehicleMapper(), number);
        return result.isEmpty() ? null : result.get(0);
    }

    public int completeExit(String number, Timestamp exitTime, double fee) {
        return jdbc.update("""
                UPDATE vehicles
                SET exit_time=?, status='EXITED', parking_fee=?
                WHERE vehicle_number=? AND status='PARKED'
                """, exitTime, fee, number);
    }

    public List<ParkingSlot> getAllSlots() {
        return jdbc.query(
                "SELECT * FROM parking_slots ORDER BY id",
                (rs, rowNum) -> new ParkingSlot(
                        rs.getInt("id"),
                        rs.getString("slot_number"),
                        rs.getString("vehicle_type"),
                        rs.getString("status")));
    }

    public List<Vehicle> getParkedVehicles() {
        return jdbc.query(
                "SELECT * FROM vehicles WHERE status='PARKED' ORDER BY entry_time",
                vehicleMapper());
    }

    public List<Vehicle> getHistory() {
        return jdbc.query(
                "SELECT * FROM vehicles WHERE status='EXITED' ORDER BY exit_time DESC",
                vehicleMapper());
    }

    public DashboardStats getStats() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM parking_slots", Integer.class);
        Integer available = jdbc.queryForObject(
                "SELECT COUNT(*) FROM parking_slots WHERE status='AVAILABLE'", Integer.class);
        Integer occupied = jdbc.queryForObject(
                "SELECT COUNT(*) FROM parking_slots WHERE status='OCCUPIED'", Integer.class);
        Integer parked = jdbc.queryForObject(
                "SELECT COUNT(*) FROM vehicles WHERE status='PARKED'", Integer.class);

        return new DashboardStats(
                total == null ? 0 : total,
                available == null ? 0 : available,
                occupied == null ? 0 : occupied,
                parked == null ? 0 : parked);
    }

    private org.springframework.jdbc.core.RowMapper<Vehicle> vehicleMapper() {
        return (rs, rowNum) -> {
            Vehicle v = new Vehicle();
            v.setId(rs.getInt("id"));
            v.setVehicleNumber(rs.getString("vehicle_number"));
            v.setOwnerName(rs.getString("owner_name"));
            v.setVehicleType(rs.getString("vehicle_type"));
            v.setSlotNumber(rs.getString("slot_number"));
            Timestamp entry = rs.getTimestamp("entry_time");
            Timestamp exit = rs.getTimestamp("exit_time");
            if (entry != null) v.setEntryTime(entry.toLocalDateTime());
            if (exit != null) v.setExitTime(exit.toLocalDateTime());
            v.setStatus(rs.getString("status"));
            v.setParkingFee(rs.getDouble("parking_fee"));
            return v;
        };
    }
}
