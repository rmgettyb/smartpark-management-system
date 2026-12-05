package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingCheckInCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingLotFullException;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingLotNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleAlreadyParkedException;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingLotCheckInProcessorTest {

    @Mock
    private ParkingRepository parkingRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    private ParkingLotCheckInProcessor processor;

    private ParkingLot parkingLot;
    private Vehicle vehicle;
    private ParkingCheckInCommand command;

    @BeforeEach
    void setUp() {
        processor = new ParkingLotCheckInProcessor(parkingRepository, vehicleRepository);

        parkingLot = ParkingLot.builder()
                .parkingLotId("lot-1")
                .location("Downtown")
                .capacity(10)
                .occupiedSpaces(2)
                .costPerMinute(new BigDecimal("0.50"))
                .build();

        vehicle = Vehicle.builder()
                .licensePlate("ABC-123")
                .type("CAR")
                .ownersName("John Doe")
                .build();

        command = ParkingCheckInCommand.builder()
                .parkingLotId("lot-1")
                .licensePlate("ABC-123")
                .build();
    }

    @Test
    void process_shouldCheckInVehicleAndReturnIt() {
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));

        Vehicle result = processor.process(command);

        assertThat(result).isSameAs(vehicle);
        assertThat(vehicle.getParkingLot()).isSameAs(parkingLot);
        assertThat(vehicle.getParkedAt()).isNotNull();
        assertThat(parkingLot.getOccupiedSpaces()).isEqualTo(3);
        verify(vehicleRepository).save(vehicle);
        verify(parkingRepository).save(parkingLot);
    }

    @Test
    void process_shouldThrowWhenParkingLotDoesNotExist() {
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingLotNotFoundException.class)
                .hasMessage("Parking lot not found with id: lot-1");

        verifyNoInteractions(vehicleRepository);
    }

    @Test
    void process_shouldThrowWhenVehicleDoesNotExist() {
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(VehicleNotFoundException.class)
                .hasMessage("No Vehicle registered yet with license plate: ABC-123");

        verify(vehicleRepository, org.mockito.Mockito.never())
                .save(org.mockito.ArgumentMatchers.any(Vehicle.class));
        verify(parkingRepository, org.mockito.Mockito.never())
                .save(org.mockito.ArgumentMatchers.any(ParkingLot.class));
    }

    @Test
    void process_shouldThrowWhenVehicleIsAlreadyParked() {
        Vehicle parkedVehicle = Vehicle.builder()
                .licensePlate("ABC-123")
                .parkingLot(parkingLot)
                .build();

        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(parkedVehicle));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(VehicleAlreadyParkedException.class)
                .hasMessage("Vehicle is already parked.");

        verify(vehicleRepository, org.mockito.Mockito.never())
                .save(org.mockito.ArgumentMatchers.any(Vehicle.class));
        verify(parkingRepository, org.mockito.Mockito.never())
                .save(org.mockito.ArgumentMatchers.any(ParkingLot.class));
    }

    @Test
    void process_shouldThrowWhenParkingLotIsFull() {
        parkingLot.setOccupiedSpaces(parkingLot.getCapacity());

        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingLotFullException.class)
                .hasMessage("Parking lot is full.");

        assertThat(vehicle.getParkingLot()).isSameAs(parkingLot);
        verify(vehicleRepository, org.mockito.Mockito.never())
                .save(org.mockito.ArgumentMatchers.any(Vehicle.class));
        verify(parkingRepository, org.mockito.Mockito.never())
                .save(org.mockito.ArgumentMatchers.any(ParkingLot.class));
    }
}
