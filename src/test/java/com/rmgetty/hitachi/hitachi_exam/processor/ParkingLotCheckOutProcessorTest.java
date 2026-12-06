package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotCheckOutCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingCheckoutResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingCheckoutException;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleNotParkedException;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.math.BigDecimal;
import java.time.Clock;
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

        LocalDateTime checkInTime = LocalDateTime.now(Clock.systemUTC()).minusMinutes(10);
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
        LocalDateTime checkInTime = vehicle.getParkedAt();

        ParkingCheckoutResponseCommand response = processor.process(command);

        assertThat(response.getLicensePlate()).isEqualTo("ABC-123");
        assertThat(response.getParkingLotId()).isEqualTo("lot-1");
        assertThat(response.getCheckInTime()).isEqualTo(checkInTime);
        assertThat(response.getCheckOutTime()).isNotNull();
        assertThat(response.getParkingFee()).isEqualByComparingTo("245.00");
        assertThat(vehicle.getParkingLot()).isNull();
        assertThat(vehicle.getParkedAt()).isNull();
        assertThat(parkingLot.getOccupiedSpaces()).isEqualTo(2);
        verify(vehicleRepository).save(vehicle);
        verify(parkingRepository).save(parkingLot);
    }

    @Test
    void process_shouldWrapWhenVehicleDoesNotExist() {
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckoutException.class)
                .hasMessage("Unable to complete vehicle checkout.")
                .hasCauseInstanceOf(VehicleNotFoundException.class);

        verify(parkingRepository, never()).findById(any());
        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }

    @Test
    void process_shouldWrapWhenVehicleIsNotParked() {
        vehicle.setParkingLot(null);
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckoutException.class)
                .hasMessage("Unable to complete vehicle checkout.")
                .hasCauseInstanceOf(VehicleNotParkedException.class);

        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }

    @Test
    void process_shouldWrapWhenNoOccupiedSpacesExist() {
        parkingLot.setOccupiedSpaces(0);
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckoutException.class)
                .hasMessage("Unable to complete vehicle checkout.")
                .hasCauseInstanceOf(IllegalStateException.class);

        verify(vehicleRepository, never()).save(any(Vehicle.class));
        verify(parkingRepository, never()).save(any(ParkingLot.class));
    }

    @Test
    void process_shouldTranslateDatabaseFailureDuringSave() {
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(vehicle))
                .thenThrow(new DataAccessResourceFailureException("Database unavailable"));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(ParkingCheckoutException.class)
                .hasMessage("Unable to complete vehicle checkout.")
                .hasCauseInstanceOf(DataAccessResourceFailureException.class);
    }
}
