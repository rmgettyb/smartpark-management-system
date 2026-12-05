package com.rmgetty.hitachi.hitachi_exam.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingLotCheckOutCommand {

    @NotBlank(message = "License plate is required.")
    @Pattern(
            regexp = "^[A-Za-z0-9-]+$",
            message = "License plate must contain only letters, numbers, and dashes."
    )
    private String licensePlate;
}
