package com.rmgetty.hitachi.hitachi_exam.controller;

import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingCheckInCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingCheckoutResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingLotResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotCheckOutCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.service.ParkingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ParkingLotControllerTest {

    @Mock
    private ParkingService parkingService;

    private ParkingLotController controller;

    @BeforeEach
    void setUp() {
        controller = new ParkingLotController(parkingService);
    }

    @Test
    void createParkingLot_shouldReturnCreatedResponse() {
        ParkingRegistrationCommand command = ParkingRegistrationCommand.builder().build();
        ParkingLotResponseCommand response = ParkingLotResponseCommand.builder()
                .parkingLotId("lot-1")
                .build();
        when(parkingService.register(command)).thenReturn(response);

        ResponseEntity<ParkingLotResponseCommand> result =
                controller.createParkingLot(command);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isSameAs(response);
        verify(parkingService).register(command);
    }

    @Test
    void view_shouldReturnOkResponse() {
        ParkingLotResponseCommand response = ParkingLotResponseCommand.builder()
                .parkingLotId("lot-1")
                .build();
        when(parkingService.view("lot-1")).thenReturn(response);

        ResponseEntity<ParkingLotResponseCommand> result =
                controller.view("lot-1");

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isSameAs(response);
        verify(parkingService).view("lot-1");
    }

    @Test
    void view_shouldBindParkingLotIdFromQueryParameter() throws Exception {
        ParkingLotResponseCommand response = ParkingLotResponseCommand.builder()
                .occupancy(2)
                .availability(8)
                .build();
        when(parkingService.view("lot-1")).thenReturn(response);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(get("/api/v1/parking-lots/view").param("parkingLotId", "lot-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.occupancy").value(2))
                .andExpect(jsonPath("$.availability").value(8));

        verify(parkingService).view("lot-1");
    }

    @Test
    void checkIn_shouldReturnOkResponse() {
        ParkingCheckInCommand command = ParkingCheckInCommand.builder()
                .parkingLotId("lot-1")
                .licensePlate("ABC-123")
                .build();
        VehicleResponseDTO response = VehicleResponseDTO.builder()
                .licensePlate("ABC-123")
                .build();
        when(parkingService.checkIn(command)).thenReturn(response);

        ResponseEntity<VehicleResponseDTO> result =
                controller.checkIn(command);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isSameAs(response);
        verify(parkingService).checkIn(command);
    }

    @Test
    void checkOut_shouldReturnOkResponse() {
        ParkingLotCheckOutCommand command = ParkingLotCheckOutCommand.builder()
                .licensePlate("ABC-123")
                .build();
        ParkingCheckoutResponseCommand response =
                ParkingCheckoutResponseCommand.builder()
                        .licensePlate("ABC-123")
                        .build();
        when(parkingService.checkOut(command)).thenReturn(response);

        ResponseEntity<ParkingCheckoutResponseCommand> result =
                controller.checkOut(command);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isSameAs(response);
        verify(parkingService).checkOut(command);
    }
}
