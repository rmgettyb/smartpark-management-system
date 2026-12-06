package com.rmgetty.hitachi.hitachi_exam.service;

import com.rmgetty.hitachi.hitachi_exam.dto.request.VehicleRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.enums.VehicleType;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleRegistrationException;
import com.rmgetty.hitachi.hitachi_exam.processor.VehicleRegistrationProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceImplTest {

    @Mock
    private VehicleRegistrationProcessor registrationProcessor;

    private VehicleServiceImpl vehicleService;

    @BeforeEach
    void setUp() {
        vehicleService = new VehicleServiceImpl(registrationProcessor);
    }

    @Test
    void register_shouldReturnResponseFromRegisteredVehicle() {
        VehicleRegistrationCommand command = VehicleRegistrationCommand.builder()
                .licensePlate("ABC-123")
                .type(VehicleType.CAR)
                .ownersName("John Doe")
                .build();
        Vehicle vehicle = Vehicle.builder()
                .licensePlate("ABC-123")
                .type("CAR")
                .ownersName("John Doe")
                .build();
        when(registrationProcessor.process(command)).thenReturn(vehicle);

        VehicleResponseDTO response = vehicleService.register(command);

        assertThat(response.getLicensePlate()).isEqualTo("ABC-123");
        assertThat(response.getVehicleType()).isEqualTo("CAR");
        assertThat(response.getOwnersName()).isEqualTo("John Doe");
        verify(registrationProcessor).process(command);
    }

    @Test
    void register_shouldPropagateProcessorFailure() {
        VehicleRegistrationCommand command = VehicleRegistrationCommand.builder()
                .licensePlate("ABC-123")
                .type(VehicleType.CAR)
                .ownersName("John Doe")
                .build();
        VehicleRegistrationException exception = new VehicleRegistrationException(
                "Unable to complete vehicle registration.", new RuntimeException("Database unavailable"));
        when(registrationProcessor.process(command)).thenThrow(exception);

        assertThatThrownBy(() -> vehicleService.register(command))
                .isSameAs(exception);
        verify(registrationProcessor).process(command);
    }
}
