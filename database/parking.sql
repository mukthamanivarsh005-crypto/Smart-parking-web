CREATE DATABASE IF NOT EXISTS smart_parking;
USE smart_parking;

CREATE TABLE IF NOT EXISTS parking_slots (
    id INT PRIMARY KEY AUTO_INCREMENT,
    slot_number VARCHAR(10) UNIQUE NOT NULL,
    vehicle_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
);

CREATE TABLE IF NOT EXISTS vehicles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_number VARCHAR(20) NOT NULL,
    owner_name VARCHAR(100) NOT NULL,
    vehicle_type VARCHAR(20) NOT NULL,
    slot_number VARCHAR(10),
    entry_time DATETIME,
    exit_time DATETIME,
    status VARCHAR(20) NOT NULL DEFAULT 'PARKED',
    parking_fee DECIMAL(10,2) NOT NULL DEFAULT 0,
    INDEX idx_vehicle_number (vehicle_number),
    INDEX idx_status (status)
);

INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'B01', 'BIKE', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='B01');
INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'B02', 'BIKE', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='B02');
INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'B03', 'BIKE', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='B03');
INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'B04', 'BIKE', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='B04');
INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'B05', 'BIKE', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='B05');

INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'C01', 'CAR', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='C01');
INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'C02', 'CAR', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='C02');
INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'C03', 'CAR', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='C03');
INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'C04', 'CAR', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='C04');
INSERT INTO parking_slots (slot_number, vehicle_type, status)
SELECT 'C05', 'CAR', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM parking_slots WHERE slot_number='C05');
