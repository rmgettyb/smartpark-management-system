package com.rmgetty.hitachi.hitachi_exam.service;

import com.rmgetty.hitachi.hitachi_exam.dto.request.VehicleRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.processor.VehicleRegistrationProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VehicleServiceImpl implements VehicleService{

    private final VehicleRegistrationProcessor registrationProcessor;

    public VehicleServiceImpl(VehicleRegistrationProcessor registrationProcessor) {
        this.registrationProcessor = registrationProcessor;
    }

    @Override
    public VehicleResponseDTO register(VehicleRegistrationCommand command) {
        log.info("Starting vehicle registration process");
        Vehicle vehicle = registrationProcessor.process(command);
        log.info("Vehicle registration process completed successfully");
        return VehicleResponseDTO.builder()
                .licensePlate(vehicle.getLicensePlate())
                .vehicleType(vehicle.getType())
                .ownersName(vehicle.getOwnersName())
                .build();
    }
}
