package com.rmgetty.hitachi.hitachi_exam.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingRegistrationCommand {

    @NotBlank(message = "Location is required.")
    private String location;

    @NotNull(message = "Capacity is required.")
    @Min(value = 1, message = "Capacity must be at least 1.")
    private Integer capacity;

    @NotNull(message = "Cost per minute is required.")
    @DecimalMin(value = "0.00", message = "Cost per minute cannot be negative.")
    @Digits(
            integer = 10,
            fraction = 2,
            message = "Cost per minute must have at most 10 digits before the decimal point and 2 after it."
    )
    private BigDecimal costPerMinute;
}
