package com.rmgetty.hitachi.hitachi_exam.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingCheckInCommand {

    @NotBlank(message = "Lot ID is required.")
    @Size(max = 50, message = "Lot ID must not exceed 50 characters.")
    private String parkingLotId;

    @NotBlank(message = "License plate is required.")
    @Pattern(
            regexp = "^[A-Za-z0-9-]+$",
            message = "License plate must contain only letters, numbers, and dashes."
    )
    private String licensePlate;
}
