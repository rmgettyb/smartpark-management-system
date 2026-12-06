package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.common.BaseVehicleEntityService;
import com.rmgetty.hitachi.hitachi_exam.dto.request.VehicleRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleAlreadyRegistedException;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleRegistrationException;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class VehicleRegistrationProcessor extends BaseVehicleEntityService implements Processor<VehicleRegistrationCommand, Vehicle>{

    public VehicleRegistrationProcessor(VehicleRepository vehicleRepository) {
        super(vehicleRepository);
    }

    @Override
    public Vehicle process(VehicleRegistrationCommand command) {
        try {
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
            return vehicle;
        } catch (Exception ex){
            log.error("Unexpected error occurred during vehicle registration", ex);
            throw new VehicleRegistrationException("Unable to complete vehicle registration.", ex);
        }
    }
}
