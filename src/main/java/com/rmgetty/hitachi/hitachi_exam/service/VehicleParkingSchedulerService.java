package com.rmgetty.hitachi.hitachi_exam.service;

import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleParkingSchedulerService {

    private final VehicleRepository vehicleRepository;
    private final ParkingRepository parkingRepository;

    @Transactional
    public void removeExpiredVehicles() {
        log.info("Starting scheduled task to remove expired vehicles from parking lots");
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(15);

        List<Vehicle> expiredVehicles =
                vehicleRepository
                        .findAllByParkingLotIsNotNullAndParkedAtBefore(cutoff);

        for (Vehicle vehicle : expiredVehicles) {

            ParkingLot parkingLot = vehicle.getParkingLot();

            vehicle.unpark();
            parkingLot.releaseSpace();

            vehicleRepository.save(vehicle);
            parkingRepository.save(parkingLot);

            log.info(
                    "Automatically removed vehicle {} from parking lot {}",
                    vehicle.getLicensePlate(),
                    parkingLot.getParkingLotId()
            );
        }
    }
}