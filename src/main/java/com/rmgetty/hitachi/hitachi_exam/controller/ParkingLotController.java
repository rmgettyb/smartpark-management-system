package com.rmgetty.hitachi.hitachi_exam.controller;

import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingCheckInCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotCheckOutCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotViewCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingCheckoutResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingLotResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.service.ParkingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/parking-lots")
@RequiredArgsConstructor
public class ParkingLotController {

    private final ParkingService parkingService;

    @PostMapping
    public ResponseEntity<ParkingLotResponseCommand> createParkingLot(
            @Valid @RequestBody ParkingRegistrationCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(parkingService.register(command));
    }

    @GetMapping("/view")
    public ResponseEntity<ParkingLotResponseCommand> view(
            @Valid @RequestBody ParkingLotViewCommand command) {
        return ResponseEntity.status(HttpStatus.OK).body(parkingService.view(command));
    }

    @PostMapping("/check-in")
    public ResponseEntity<VehicleResponseDTO> checkIn(
            @Valid @RequestBody ParkingCheckInCommand command) {

        return ResponseEntity.status(HttpStatus.OK).body(parkingService.checkIn(command));
    }

    @PostMapping("/check-out")
    public ResponseEntity<ParkingCheckoutResponseCommand> checkOut(
            @Valid @RequestBody ParkingLotCheckOutCommand command) {
        return ResponseEntity.status(HttpStatus.OK).body(parkingService.checkOut(command));
    }

}
