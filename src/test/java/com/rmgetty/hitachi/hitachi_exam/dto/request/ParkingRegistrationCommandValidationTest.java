package com.rmgetty.hitachi.hitachi_exam.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ParkingRegistrationCommandValidationTest {

    @Test
    void costPerMinuteAllowsAtMostTwoFractionalDigits() {
        try (var validatorFactory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = validatorFactory.getValidator();
            ParkingRegistrationCommand validCommand = ParkingRegistrationCommand.builder()
                    .location("Downtown")
                    .capacity(10)
                    .costPerMinute(new BigDecimal("12.50"))
                    .build();
            ParkingRegistrationCommand invalidCommand = ParkingRegistrationCommand.builder()
                    .location("Downtown")
                    .capacity(10)
                    .costPerMinute(new BigDecimal("12.345"))
                    .build();

            assertThat(validator.validate(validCommand)).isEmpty();
            assertThat(validator.validate(invalidCommand))
                    .anySatisfy(violation -> assertThat(violation.getMessage())
                            .isEqualTo("Cost per minute must have at most 10 digits before the decimal point and 2 after it."));
        }
    }
}
