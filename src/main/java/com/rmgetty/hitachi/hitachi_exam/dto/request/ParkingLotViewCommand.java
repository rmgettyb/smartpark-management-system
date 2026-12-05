package com.rmgetty.hitachi.hitachi_exam.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class ParkingLotViewCommand {

    @NotBlank(message = "Lot ID is required.")
    @Size(max = 50, message = "Lot ID must not exceed 50 characters.")
    private String parkingLotId;
}
