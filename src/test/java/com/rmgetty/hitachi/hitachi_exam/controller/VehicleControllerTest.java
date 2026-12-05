package com.rmgetty.hitachi.hitachi_exam.controller;

import com.rmgetty.hitachi.hitachi_exam.dto.request.VehicleRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.enums.VehicleType;
import com.rmgetty.hitachi.hitachi_exam.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleControllerTest {

    @Mock
    private VehicleService vehicleService;

    private VehicleController controller;

    @BeforeEach
    void setUp() {
        controller = new VehicleController(vehicleService);
    }

    @Test
    void register_shouldReturnCreatedResponse() {
        VehicleRegistrationCommand command = VehicleRegistrationCommand.builder()
                .licensePlate("ABC-123")
                .type(VehicleType.CAR)
                .ownersName("John Doe")
                .build();
        VehicleResponseDTO response = VehicleResponseDTO.builder()
                .licensePlate("ABC-123")
                .vehicleType("CAR")
                .ownersName("John Doe")
                .build();
        when(vehicleService.register(command)).thenReturn(response);

        ResponseEntity<VehicleResponseDTO> result = controller.register(command);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isSameAs(response);
        verify(vehicleService).register(command);
    }
}
