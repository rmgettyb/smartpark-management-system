package com.rmgetty.hitachi.hitachi_exam.entity;


import com.rmgetty.hitachi.hitachi_exam.exception.VehicleAlreadyParkedException;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Vehicle {
    @Id
    private String licensePlate;
    private String type;
    private String ownersName;
    @ManyToOne
    @JoinColumn(name = "parking_lot_id")
    private ParkingLot parkingLot;
    private LocalDateTime parkedAt;


    public void park(ParkingLot parkingLot) {
        if (this.parkingLot != null) {
            throw new VehicleAlreadyParkedException(
                    "Vehicle is already parked."
            );
        }

        this.parkingLot = parkingLot;
        this.parkedAt = LocalDateTime.now(Clock.system(ZoneId.of("Asia/Manila")));
    }

    public LocalDateTime unpark() {
        if (this.parkingLot == null) {
            throw new IllegalStateException(
                    "Vehicle is not currently parked."
            );
        }

        LocalDateTime checkInTime = this.parkedAt;

        this.parkingLot = null;
        this.parkedAt = null;

        return checkInTime;
    }
}
