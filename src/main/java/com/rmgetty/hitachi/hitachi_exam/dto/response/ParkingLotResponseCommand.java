package com.rmgetty.hitachi.hitachi_exam.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ParkingLotResponseCommand {

    private String licensePlate;
    private String parkingLotId;
    private Integer occupancy;
    private Integer availability;
    private String location;
    private List<VehicleResponseDTO> vehicles;

    private Integer capacity;
    private BigDecimal costPerMinute;
}
