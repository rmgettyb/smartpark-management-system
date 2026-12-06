package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingLotRegistrationException;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParkingLotRegistrationProcessor implements Processor<ParkingRegistrationCommand,ParkingLot>{

    private final ParkingRepository repository;

    @Override
    public ParkingLot process(ParkingRegistrationCommand command) {
        log.info("Starting parking lot registration process");

        try {
            ParkingLot parkingLot = ParkingLot.builder()
                    .parkingLotId(UUID.randomUUID().toString())
                    .capacity(command.getCapacity())
                    .location(command.getLocation())
                    .occupiedSpaces(0)
                    .costPerMinute(command.getCostPerMinute())
                    .build();

            repository.save(parkingLot);

            log.info("Parking lot registration process completed successfully");
            return parkingLot;
        } catch (Exception ex) {
            log.error("Unexpected error occurred during parking lot registration", ex);
            throw new ParkingLotRegistrationException(
                    "Unable to complete parking lot registration.", ex);
        }
    }
}
