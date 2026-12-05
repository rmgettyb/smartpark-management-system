package com.rmgetty.hitachi.hitachi_exam.service;

import com.rmgetty.hitachi.hitachi_exam.common.BaseParkingEntityService;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingCheckInCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotCheckOutCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotViewCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingCheckoutResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingLotResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.processor.ParkingLotCheckInProcessor;
import com.rmgetty.hitachi.hitachi_exam.processor.ParkingLotCheckOutProcessor;
import com.rmgetty.hitachi.hitachi_exam.processor.ParkingLotRegistrationProcessor;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class ParkingServiceImpl extends BaseParkingEntityService implements ParkingService {

    private final ParkingLotCheckInProcessor checkInProcessor;
    private final ParkingLotCheckOutProcessor checkOutProcessor;
    private final ParkingLotRegistrationProcessor registrationProcessor;

    public ParkingServiceImpl(
            ParkingRepository parkingRepository,
            VehicleRepository vehicleRepository, ParkingLotCheckInProcessor checkInProcessor, ParkingLotCheckOutProcessor checkOutProcessor, ParkingLotRegistrationProcessor registrationProcessor) {
        super(vehicleRepository, parkingRepository);
        this.checkInProcessor = checkInProcessor;
        this.checkOutProcessor = checkOutProcessor;
        this.registrationProcessor = registrationProcessor;
    }

    @Override
    public ParkingLotResponseCommand register(ParkingRegistrationCommand command) {
        log.info("Registering parking lot with command: {}", command);
        ParkingLot parkingLot = registrationProcessor.process(command);
        log.info("Parking lot registered successfully with id: {}", parkingLot.getParkingLotId());
        return ParkingLotResponseCommand.builder()
                .parkingLotId(parkingLot.getParkingLotId())
                .capacity(parkingLot.getCapacity())
                .availability(parkingLot.getAvailableSpaces())
                .location(parkingLot.getLocation())
                .costPerMinute(parkingLot.getCostPerMinute())
                .build();
    }

    @Override
    public VehicleResponseDTO checkIn(ParkingCheckInCommand command) {
        log.info("Processing check-in for command: {}", command);
        Vehicle vehicle = checkInProcessor.process(command);
        log.info("Vehicle checked in successfully. License plate: {}, Parking lot: {}",
                vehicle.getLicensePlate(), vehicle.getParkingLot().getParkingLotId());
        
        return VehicleResponseDTO.builder()
                .licensePlate(vehicle.getLicensePlate())
                .vehicleType(vehicle.getType())
                .parkingLotId(vehicle.getParkingLot().getParkingLotId())
                .checkInTime(vehicle.getParkedAt())
                .build();
    }

    @Override
    public ParkingCheckoutResponseCommand checkOut(ParkingLotCheckOutCommand command) {
        log.info("Processing check-out for command: {}", command);
        ParkingCheckoutResponseCommand response = checkOutProcessor.process(command);
        log.info("Vehicle checked out successfully: {}", response);
        return response;
    }

    @Override
    public ParkingLotResponseCommand view(ParkingLotViewCommand command) {
        log.info("Fetching parking lot details for lotId: {}", command.getParkingLotId());
        ParkingLot parkingLot = getParkingLot(command.getParkingLotId());
        Optional<List<Vehicle>> vehicles = getVehicles(command.getParkingLotId());
        log.info("Found {} vehicle(s) parked at lot: {}", vehicles.get().size(), command.getParkingLotId());

        List<VehicleResponseDTO> vehicleList = vehicles.get()
                .stream()
                .map(vehicle -> VehicleResponseDTO
                        .builder().
                        licensePlate(vehicle.getLicensePlate()).
                        vehicleType(vehicle.getType()).
                        build()).toList();


        ParkingLotResponseCommand response = ParkingLotResponseCommand.builder()
                .occupancy(parkingLot.getOccupiedSpaces())
                .availability(parkingLot.getAvailableSpaces())
                .vehicles(vehicleList)
                .build();
        log.info("Returning parking lot view for lotId: {}", command.getParkingLotId());
        return response;

    }


}
