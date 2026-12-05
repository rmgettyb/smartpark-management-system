package com.rmgetty.hitachi.hitachi_exam.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingServiceImplTest {

    @Mock
    private ParkingRepository parkingRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ParkingLotCheckInProcessor checkInProcessor;

    @Mock
    private ParkingLotCheckOutProcessor checkOutProcessor;

    @Mock
    private ParkingLotRegistrationProcessor registrationProcessor;

    @InjectMocks
    private ParkingServiceImpl parkingService;

    private ParkingLot parkingLot;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        parkingLot = ParkingLot.builder()
                .parkingLotId("lot-1")
                .location("Downtown")
                .capacity(10)
                .occupiedSpaces(2)
                .costPerMinute(new BigDecimal("0.50"))
                .build();

        vehicle = Vehicle.builder()
                .licensePlate("ABC-123")
                .type("Car")
                .ownersName("John Doe")
                .parkingLot(parkingLot)
                .parkedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void register_shouldReturnParkingLotResponse() {
        ParkingRegistrationCommand command = ParkingRegistrationCommand.builder()
                .location("Downtown")
                .capacity(10)
                .costPerMinute(new BigDecimal("0.50"))
                .build();

        when(registrationProcessor.process(command)).thenReturn(parkingLot);

        ParkingLotResponseCommand response = parkingService.register(command);

        assertThat(response.getParkingLotId()).isEqualTo("lot-1");
        assertThat(response.getCapacity()).isEqualTo(10);
        assertThat(response.getAvailability()).isEqualTo(8);
        assertThat(response.getLocation()).isEqualTo("Downtown");
        assertThat(response.getCostPerMinute()).isEqualByComparingTo("0.50");
        verify(registrationProcessor).process(command);
    }

    @Test
    void checkIn_shouldReturnVehicleResponse() {
        ParkingCheckInCommand command = ParkingCheckInCommand.builder()
                .parkingLotId("lot-1")
                .licensePlate("ABC-123")
                .build();

        when(checkInProcessor.process(command)).thenReturn(vehicle);

        VehicleResponseDTO response = parkingService.checkIn(command);

        assertThat(response.getLicensePlate()).isEqualTo("ABC-123");
        assertThat(response.getVehicleType()).isEqualTo("Car");
        assertThat(response.getParkingLotId()).isEqualTo("lot-1");
        assertThat(response.getCheckInTime()).isEqualTo(vehicle.getParkedAt());
        verify(checkInProcessor).process(command);
    }

    @Test
    void checkOut_shouldReturnProcessorResponse() {
        ParkingLotCheckOutCommand command = ParkingLotCheckOutCommand.builder()
                .licensePlate("ABC-123")
                .build();

        ParkingCheckoutResponseCommand expected = ParkingCheckoutResponseCommand.builder()
                .licensePlate("ABC-123")
                .parkingLotId("lot-1")
                .parkingFee(new BigDecimal("5.00"))
                .build();

        when(checkOutProcessor.process(command)).thenReturn(expected);

        ParkingCheckoutResponseCommand response = parkingService.checkOut(command);

        assertThat(response).isSameAs(expected);
        verify(checkOutProcessor).process(command);
    }

    @Test
    void view_shouldReturnParkingLotWithVehicles() {
        ParkingLotViewCommand command = ParkingLotViewCommand.builder()
                .parkingLotId("lot-1")
                .build();

        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));
        when(vehicleRepository.findAllByParkingLot_ParkingLotId("lot-1"))
                .thenReturn(List.of(vehicle));

        ParkingLotResponseCommand response = parkingService.view(command);

        assertThat(response.getOccupancy()).isEqualTo(2);
        assertThat(response.getAvailability()).isEqualTo(8);
        assertThat(response.getVehicles()).hasSize(1);
        assertThat(response.getVehicles().get(0).getLicensePlate()).isEqualTo("ABC-123");
        assertThat(response.getVehicles().get(0).getVehicleType()).isEqualTo("Car");
    }
}
