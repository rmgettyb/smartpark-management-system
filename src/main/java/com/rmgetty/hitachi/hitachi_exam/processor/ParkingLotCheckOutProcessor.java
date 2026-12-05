package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.common.BaseParkingEntityService;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingCheckoutResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotCheckOutCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
public class ParkingLotCheckOutProcessor extends BaseParkingEntityService implements Processor<ParkingLotCheckOutCommand, ParkingCheckoutResponseCommand>{

    public ParkingLotCheckOutProcessor(ParkingRepository parkingRepository, VehicleRepository vehicleRepository) {
        super(vehicleRepository, parkingRepository);
    }

    @Override
    @Transactional
    public ParkingCheckoutResponseCommand process(ParkingLotCheckOutCommand command) {
        log.info("Starting parking lot check out process");
        Vehicle vehicle = getVehicle(command.getLicensePlate());
        ParkingLot parkingLot = getParkingLot(vehicle.getParkingLot().getParkingLotId());

        BigDecimal parkingCost = calculateParkingCost(
                vehicle.getParkedAt(),
                parkingLot.getCostPerMinute()
        );

        LocalDateTime checkInTime = vehicle.unpark();
        parkingLot.releaseSpace();

        vehicleRepository.save(vehicle);
        parkingRepository.save(parkingLot);

        log.info("Parking lot check out process completed successfully. licensePlate={}, parkingCost={}",
                command.getLicensePlate(), parkingCost);

        return ParkingCheckoutResponseCommand.builder()
                .licensePlate(vehicle.getLicensePlate())
                .parkingLotId(parkingLot.getParkingLotId())
                .checkInTime(checkInTime)
                .checkOutTime(LocalDateTime.now())
                .parkingFee(parkingCost)
                .build();
    }

    private BigDecimal calculateParkingCost(LocalDateTime parkedAt, BigDecimal costPerMinute){
        long minutesParked = Duration.between(
                parkedAt,
                LocalDateTime.now()
        ).toMinutes();

        return costPerMinute.multiply(BigDecimal.valueOf(minutesParked));
    }
}
