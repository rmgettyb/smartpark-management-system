package com.rmgetty.hitachi.hitachi_exam.common;

import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BaseVehicleEntityService {

    protected final VehicleRepository vehicleRepository;

    public BaseVehicleEntityService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public Vehicle getVehicle(String licensePlate) {
        return vehicleRepository.findById(licensePlate)
                .orElseThrow(() ->
                        new VehicleNotFoundException(
                                "No Vehicle registered yet with license plate: " + licensePlate
                        )
                );
    }

    public Optional<List<Vehicle>> getVehicles(String lotId){
        List<Vehicle> vehicles = vehicleRepository.findAllByParkingLot_ParkingLotId(lotId);
        return Optional.of(vehicles);
    }
}
