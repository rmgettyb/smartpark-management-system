package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingCheckInCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingCheckInException;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
    void process_shouldWrapWhenParkingLotDoesNotExist() {
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckInException.class)
                .hasMessage("Unable to complete vehicle check-in.")
                .hasCauseInstanceOf(ParkingLotNotFoundException.class);

        verifyNoInteractions(vehicleRepository);
    }

    @Test
    void process_shouldWrapWhenVehicleDoesNotExist() {
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckInException.class)
                .hasMessage("Unable to complete vehicle check-in.")
                .hasCauseInstanceOf(VehicleNotFoundException.class);

        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }

    @Test
    void process_shouldWrapWhenVehicleIsAlreadyParked() {
        Vehicle parkedVehicle = Vehicle.builder()
                .licensePlate("ABC-123")
                .parkingLot(parkingLot)
                .build();

        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(parkedVehicle));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckInException.class)
                .hasMessage("Unable to complete vehicle check-in.")
                .hasCauseInstanceOf(VehicleAlreadyParkedException.class);

        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }

    @Test
    void process_shouldWrapWhenParkingLotIsFull() {
        parkingLot.setOccupiedSpaces(parkingLot.getCapacity());

        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckInException.class)
                .hasMessage("Unable to complete vehicle check-in.")
                .hasCauseInstanceOf(ParkingLotFullException.class);

        assertThat(vehicle.getParkingLot()).isSameAs(parkingLot);
        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }

    @Test
    void process_shouldTranslateUnexpectedFailureDuringSave() {
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(vehicle))
                .thenThrow(new RuntimeException("Unexpected error"));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckInException.class)
                .hasMessage("Unable to complete vehicle check-in.")
                .hasCauseInstanceOf(RuntimeException.class);
    }
}
