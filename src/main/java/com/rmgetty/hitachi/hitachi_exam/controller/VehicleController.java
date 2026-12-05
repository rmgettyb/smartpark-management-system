package com.rmgetty.hitachi.hitachi_exam.controller;

import com.rmgetty.hitachi.hitachi_exam.dto.request.VehicleRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;
import com.rmgetty.hitachi.hitachi_exam.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vehicle")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<VehicleResponseDTO> register(
            @RequestBody @Valid VehicleRegistrationCommand command){
        
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleService.register(command));
    }
}
