package com.rmgetty.hitachi.hitachi_exam.common;

import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingLotNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.springframework.stereotype.Service;


@Service
public class BaseParkingEntityService extends BaseVehicleEntityService{

    protected final ParkingRepository parkingRepository;

    public BaseParkingEntityService(VehicleRepository vehicleRepository, ParkingRepository parkingRepository) {
        super(vehicleRepository);
        this.parkingRepository = parkingRepository;
    }

    public ParkingLot getParkingLot(String lotId) {
        return parkingRepository.findById(lotId)
                .orElseThrow(() ->
                        new ParkingLotNotFoundException(
                                "Parking lot not found with id: " + lotId
                        )
                );
    }

}
