package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.common.BaseParkingEntityService;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingCheckInCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class ParkingLotCheckInProcessor extends BaseParkingEntityService implements Processor<ParkingCheckInCommand,Vehicle>{

    public ParkingLotCheckInProcessor(ParkingRepository parkingRepository, VehicleRepository vehicleRepository) {
        super(vehicleRepository, parkingRepository);
    }

    @Override
    @Transactional
    public Vehicle process(ParkingCheckInCommand command) {
        log.info("Starting parking lot check in process");

        ParkingLot parkingLot = getParkingLot(command.getParkingLotId());
        Vehicle vehicle = getVehicle(command.getLicensePlate());

        vehicle.park(parkingLot);

        parkingLot.occupySpace();

        vehicleRepository.save(vehicle);
        parkingRepository.save(parkingLot);

        log.info("Parking lot check in process completed successfully");
        return vehicle;
    }
}
