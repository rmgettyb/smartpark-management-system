package com.rmgetty.hitachi.hitachi_exam.service;

import com.rmgetty.hitachi.hitachi_exam.common.BaseVehicleEntityService;
import com.rmgetty.hitachi.hitachi_exam.dto.request.VehicleRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleAlreadyRegistedException;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VehicleServiceImpl extends BaseVehicleEntityService implements VehicleService{

    public VehicleServiceImpl(VehicleRepository vehicleRepository) {
        super(vehicleRepository);
    }

    @Override
    public VehicleResponseDTO register(VehicleRegistrationCommand command) {
        log.info("Starting vehicle registration process");

        if (vehicleRepository.existsById(command.getLicensePlate())){
            throw new VehicleAlreadyRegistedException( "Vehicle is already registered: " + command.getLicensePlate());
        }
        Vehicle vehicle = Vehicle.builder()
                .licensePlate(command.getLicensePlate())
                .type(String.valueOf(command.getType()))
                .ownersName(command.getOwnersName())
                .build();

        vehicleRepository.save(vehicle);

        log.info("Vehicle registration process completed successfully");
        return VehicleResponseDTO.builder()
                .licensePlate(vehicle.getLicensePlate())
                .vehicleType(vehicle.getType())
                .ownersName(vehicle.getOwnersName())
                .build();

    }
}
