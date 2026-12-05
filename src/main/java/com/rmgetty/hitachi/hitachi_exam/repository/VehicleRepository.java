package com.rmgetty.hitachi.hitachi_exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    List<Vehicle> findAllByParkingLot_ParkingLotId(String lotId);

    List<Vehicle> findAllByParkingLotIsNotNullAndParkedAtBefore(
            LocalDateTime cutoff
    );
}
