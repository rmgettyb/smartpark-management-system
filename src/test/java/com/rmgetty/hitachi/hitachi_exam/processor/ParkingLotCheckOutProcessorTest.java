package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingCheckoutResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotCheckOutCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingLotNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingLotCheckOutProcessorTest {

    @Mock
    private ParkingRepository parkingRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    private ParkingLotCheckOutProcessor processor;
    private ParkingLot parkingLot;
    private Vehicle vehicle;
    private ParkingLotCheckOutCommand command;

    @BeforeEach
    void setUp() {
        processor = new ParkingLotCheckOutProcessor(parkingRepository, vehicleRepository);

        parkingLot = ParkingLot.builder()
                .parkingLotId("lot-1")
                .capacity(10)
                .occupiedSpaces(3)
                .costPerMinute(new BigDecimal("0.50"))
                .build();

        LocalDateTime checkInTime = LocalDateTime.now().minusMinutes(10);
        vehicle = Vehicle.builder()
                .licensePlate("ABC-123")
                .type("CAR")
                .ownersName("John Doe")
                .parkingLot(parkingLot)
                .parkedAt(checkInTime)
                .build();

        command = ParkingLotCheckOutCommand.builder()
                .licensePlate("ABC-123")
                .build();
    }

    @Test
    void process_shouldCheckOutVehicleAndReturnResponse() {
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        LocalDateTime checkInTime = vehicle.getParkedAt();

        ParkingCheckoutResponseCommand response = processor.process(command);

        assertThat(response.getLicensePlate()).isEqualTo("ABC-123");
        assertThat(response.getParkingLotId()).isEqualTo("lot-1");
        assertThat(response.getCheckInTime()).isEqualTo(checkInTime);
        assertThat(response.getCheckOutTime()).isNotNull();
        assertThat(response.getParkingFee()).isEqualByComparingTo("5.00");
        assertThat(vehicle.getParkingLot()).isNull();
        assertThat(vehicle.getParkedAt()).isNull();
        assertThat(parkingLot.getOccupiedSpaces()).isEqualTo(2);
        verify(vehicleRepository).save(vehicle);
        verify(parkingRepository).save(parkingLot);
    }

    @Test
    void process_shouldThrowWhenVehicleDoesNotExist() {
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(VehicleNotFoundException.class)
                .hasMessage("No Vehicle registered yet with license plate: ABC-123");

        verify(parkingRepository, never()).findById(any());
        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }

    @Test
    void process_shouldThrowWhenParkingLotDoesNotExist() {
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingLotNotFoundException.class)
                .hasMessage("Parking lot not found with id: lot-1");

        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }

    @Test
    void process_shouldThrowWhenNoOccupiedSpacesExist() {
        parkingLot.setOccupiedSpaces(0);
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No occupied spaces to release.");

        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }
}
