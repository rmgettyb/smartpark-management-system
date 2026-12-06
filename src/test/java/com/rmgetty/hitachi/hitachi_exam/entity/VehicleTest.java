package com.rmgetty.hitachi.hitachi_exam.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VehicleTest {

    @Test
    void unparkThrowsWhenVehicleIsNotParked() {
        Vehicle vehicle = new Vehicle();

        assertThatThrownBy(vehicle::unpark)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Vehicle is not currently parked.");
    }
}
