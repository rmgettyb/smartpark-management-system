package com.rmgetty.hitachi.hitachi_exam.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VehicleResponseDTO {
    private String licensePlate;
    private String vehicleType;
    private String ownersName;

    private String parkingLotId;
    private LocalDateTime checkInTime;
}
