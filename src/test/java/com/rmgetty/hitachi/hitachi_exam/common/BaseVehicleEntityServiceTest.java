package com.rmgetty.hitachi.hitachi_exam.common;

import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BaseVehicleEntityServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    private BaseVehicleEntityService service;

    @BeforeEach
    void setUp() {
        service = new BaseVehicleEntityService(vehicleRepository);
    }

    @Test
    void getVehicle_shouldReturnVehicleWhenFound() {
        Vehicle vehicle = Vehicle.builder()
                .licensePlate("ABC-123")
                .build();
        when(vehicleRepository.findById("ABC-123")).thenReturn(Optional.of(vehicle));

        Vehicle result = service.getVehicle("ABC-123");

        assertThat(result).isSameAs(vehicle);
        verify(vehicleRepository).findById("ABC-123");
    }

    @Test
    void getVehicle_shouldThrowWhenVehicleIsNotFound() {
        when(vehicleRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getVehicle("MISSING"))
                .isInstanceOf(VehicleNotFoundException.class)
                .hasMessage("No Vehicle registered yet with license plate: MISSING");

        verify(vehicleRepository).findById("MISSING");
    }

    @Test
    void getVehicles_shouldReturnOptionalContainingVehicles() {
        List<Vehicle> vehicles = List.of(
                Vehicle.builder().licensePlate("ABC-123").build(),
                Vehicle.builder().licensePlate("XYZ-789").build()
        );
        when(vehicleRepository.findAllByParkingLot_ParkingLotId("lot-1"))
                .thenReturn(vehicles);

        Optional<List<Vehicle>> result = service.getVehicles("lot-1");

        assertThat(result).isPresent();
        assertThat(result.orElseThrow()).isSameAs(vehicles);
        verify(vehicleRepository).findAllByParkingLot_ParkingLotId("lot-1");
    }

    @Test
    void getVehicles_shouldReturnPresentOptionalWhenNoVehiclesFound() {
        when(vehicleRepository.findAllByParkingLot_ParkingLotId("empty-lot"))
                .thenReturn(List.of());

        Optional<List<Vehicle>> result = service.getVehicles("empty-lot");

        assertThat(result).isPresent();
        assertThat(result.orElseThrow()).isEmpty();
        verify(vehicleRepository).findAllByParkingLot_ParkingLotId("empty-lot");
    }
}
