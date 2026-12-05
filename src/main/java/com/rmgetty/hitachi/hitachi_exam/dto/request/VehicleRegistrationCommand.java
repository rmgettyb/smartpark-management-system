package com.rmgetty.hitachi.hitachi_exam.dto.request;

import com.rmgetty.hitachi.hitachi_exam.enums.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRegistrationCommand {

    @NotBlank(message = "License plate is required.")
    @Pattern(
            regexp = "^[A-Za-z0-9-]+$",
            message = "License plate must contain only letters, numbers, and dashes."
    )
    private String licensePlate;

    @NotNull(message = "Vehicle type is required.")
    private VehicleType type;

    @NotBlank(message = "Owner name is required.")
    @Pattern(
            regexp = "^[a-zA-Z ]+$",
            message = "Owner name must contain only letters and spaces."
    )
    private String ownersName;

}
