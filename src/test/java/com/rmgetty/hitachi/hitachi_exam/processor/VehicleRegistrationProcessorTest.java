package com.rmgetty.hitachi.hitachi_exam.processor;

import com.rmgetty.hitachi.hitachi_exam.dto.request.VehicleRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.enums.VehicleType;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleAlreadyRegistedException;
import com.rmgetty.hitachi.hitachi_exam.exception.VehicleRegistrationException;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleRegistrationProcessorTest {

    @Mock
    private VehicleRepository vehicleRepository;

    private VehicleRegistrationProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new VehicleRegistrationProcessor(vehicleRepository);
    }

    @Test
    void process_shouldSaveAndReturnNewVehicle() {
        VehicleRegistrationCommand command = VehicleRegistrationCommand.builder()
                .licensePlate("ABC-123")
                .type(VehicleType.CAR)
                .ownersName("John Doe")
                .build();
        when(vehicleRepository.existsById("ABC-123")).thenReturn(false);

        Vehicle result = processor.process(command);

        assertThat(result.getLicensePlate()).isEqualTo("ABC-123");
        assertThat(result.getType()).isEqualTo("CAR");
        assertThat(result.getOwnersName()).isEqualTo("John Doe");

        ArgumentCaptor<Vehicle> vehicleCaptor = ArgumentCaptor.forClass(Vehicle.class);
        verify(vehicleRepository).save(vehicleCaptor.capture());
        assertThat(vehicleCaptor.getValue()).isEqualTo(result);
    }

    @Test
    void process_shouldWrapAlreadyRegisteredVehicle() {
        VehicleRegistrationCommand command = VehicleRegistrationCommand.builder()
                .licensePlate("ABC-123")
                .type(VehicleType.CAR)
                .ownersName("John Doe")
                .build();
        when(vehicleRepository.existsById("ABC-123")).thenReturn(true);

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(VehicleRegistrationException.class)
                .hasMessage("Unable to complete vehicle registration.")
                .hasCauseInstanceOf(VehicleAlreadyRegistedException.class)
                .hasRootCauseMessage("Vehicle is already registered: ABC-123");

        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void process_shouldWrapRepositoryFailure() {
        VehicleRegistrationCommand command = VehicleRegistrationCommand.builder()
                .licensePlate("ABC-123")
                .type(VehicleType.CAR)
                .ownersName("John Doe")
                .build();
        when(vehicleRepository.existsById("ABC-123")).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class)))
                .thenThrow(new DataAccessResourceFailureException("Database unavailable"));

        assertThatThrownBy(() -> processor.process(command))
                .isInstanceOf(VehicleRegistrationException.class)
                .hasMessage("Unable to complete vehicle registration.")
                .hasCauseInstanceOf(DataAccessResourceFailureException.class)
                .hasRootCauseMessage("Database unavailable");
    }
}
