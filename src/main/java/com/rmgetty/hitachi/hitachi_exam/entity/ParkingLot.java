package com.rmgetty.hitachi.hitachi_exam.entity;

import com.rmgetty.hitachi.hitachi_exam.exception.ParkingLotFullException;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class ParkingLot {
    @Id
    private String parkingLotId;
    private String location;
    private int capacity;
    private int occupiedSpaces;
    private BigDecimal costPerMinute;

    public void occupySpace() {
        if (occupiedSpaces >= capacity) {
            throw new ParkingLotFullException("Parking lot is full.");
        }

        occupiedSpaces++;
    }

    public void releaseSpace() {
        if (occupiedSpaces <= 0) {
            throw new IllegalStateException("No occupied spaces to release.");
        }

        occupiedSpaces--;
    }

    public int getAvailableSpaces() {
        return capacity - occupiedSpaces;
    }
}
