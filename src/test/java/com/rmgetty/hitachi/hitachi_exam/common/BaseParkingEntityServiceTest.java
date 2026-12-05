package com.rmgetty.hitachi.hitachi_exam.common;

import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.exception.ParkingLotNotFoundException;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BaseParkingEntityServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ParkingRepository parkingRepository;

    private BaseParkingEntityService service;

    @BeforeEach
    void setUp() {
        service = new BaseParkingEntityService(vehicleRepository, parkingRepository);
    }

    @Test
    void getParkingLot_shouldReturnLotWhenFound() {
        ParkingLot parkingLot = ParkingLot.builder()
                .parkingLotId("lot-1")
                .build();
        when(parkingRepository.findById("lot-1")).thenReturn(Optional.of(parkingLot));

        ParkingLot result = service.getParkingLot("lot-1");

        assertThat(result).isSameAs(parkingLot);
        verify(parkingRepository).findById("lot-1");
    }

    @Test
    void getParkingLot_shouldThrowWhenLotIsNotFound() {
        when(parkingRepository.findById("missing-lot")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getParkingLot("missing-lot"))
                .isInstanceOf(ParkingLotNotFoundException.class)
                .hasMessage("Parking lot not found with id: missing-lot");

        verify(parkingRepository).findById("missing-lot");
    }
}
