package com.rmgetty.hitachi.hitachi_exam.service;

import com.rmgetty.hitachi.hitachi_exam.dto.request.VehicleRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.enums.VehicleType;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleAlreadyRegistedException;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    private VehicleServiceImpl vehicleService;

    @BeforeEach
    void setUp() {
        vehicleService = new VehicleServiceImpl(vehicleRepository);
    }

    @Test
    void register_shouldSaveVehicleAndReturnResponse() {
        VehicleRegistrationCommand command = VehicleRegistrationCommand.builder()
                .licensePlate("ABC-123")
                .type(VehicleType.CAR)
                .ownersName("John Doe")
                .build();

        when(vehicleRepository.existsById("ABC-123")).thenReturn(false);

        VehicleResponseDTO response = vehicleService.register(command);

        assertThat(response.getLicensePlate()).isEqualTo("ABC-123");
        assertThat(response.getVehicleType()).isEqualTo("CAR");
        assertThat(response.getOwnersName()).isEqualTo("John Doe");

        ArgumentCaptor<Vehicle> vehicleCaptor = ArgumentCaptor.forClass(Vehicle.class);
        verify(vehicleRepository).save(vehicleCaptor.capture());
        assertThat(vehicleCaptor.getValue().getLicensePlate()).isEqualTo("ABC-123");
        assertThat(vehicleCaptor.getValue().getType()).isEqualTo("CAR");
        assertThat(vehicleCaptor.getValue().getOwnersName()).isEqualTo("John Doe");
    }

    @Test
    void register_shouldThrowWhenVehicleIsAlreadyRegistered() {
        VehicleRegistrationCommand command = VehicleRegistrationCommand.builder()
                .licensePlate("ABC-123")
                .type(VehicleType.CAR)
                .ownersName("John Doe")
                .build();

        when(vehicleRepository.existsById("ABC-123")).thenReturn(true);

        assertThatThrownBy(() -> vehicleService.register(command))
                .isInstanceOf(VehicleAlreadyRegistedException.class)
                .hasMessage("Vehicle is already registered: ABC-123");

        verify(vehicleRepository, never()).save(org.mockito.ArgumentMatchers.any(Vehicle.class));
    }
}
