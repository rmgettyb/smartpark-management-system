package com.rmgetty.hitachi.hitachi_exam.service;

import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import com.rmgetty.hitachi.hitachi_exam.entity.Vehicle;
import com.rmgetty.hitachi.hitachi_exam.repository.ParkingRepository;
import com.rmgetty.hitachi.hitachi_exam.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleParkingSchedulerServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ParkingRepository parkingRepository;

    private VehicleParkingSchedulerService schedulerService;

    @BeforeEach
    void setUp() {
        schedulerService = new VehicleParkingSchedulerService(vehicleRepository, parkingRepository);
    }

    @Test
    void removeExpiredVehicles_shouldQueryForVehiclesOlderThanFifteenMinutes() {
        LocalDateTime beforeCall = LocalDateTime.now();
        when(vehicleRepository.findAllByParkingLotIsNotNullAndParkedAtBefore(
                org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(List.of());

        schedulerService.removeExpiredVehicles();

        LocalDateTime afterCall = LocalDateTime.now();
        ArgumentCaptor<LocalDateTime> cutoffCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(vehicleRepository).findAllByParkingLotIsNotNullAndParkedAtBefore(cutoffCaptor.capture());
        assertThat(cutoffCaptor.getValue())
                .isBetween(beforeCall.minusMinutes(15), afterCall.minusMinutes(15));
        verifyNoInteractions(parkingRepository);
        verify(vehicleRepository, never()).save(org.mockito.ArgumentMatchers.any(Vehicle.class));
    }

    @Test
    void removeExpiredVehicles_shouldUnparkVehiclesAndReleaseAndSaveTheirLots() {
        ParkingLot firstLot = parkingLot("LOT-1", 2);
        ParkingLot secondLot = parkingLot("LOT-2", 1);
        Vehicle firstVehicle = vehicle("ABC-123", firstLot);
        Vehicle secondVehicle = vehicle("XYZ-789", secondLot);
        when(vehicleRepository.findAllByParkingLotIsNotNullAndParkedAtBefore(
                org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(List.of(firstVehicle, secondVehicle));

        schedulerService.removeExpiredVehicles();

        assertThat(firstVehicle.getParkingLot()).isNull();
        assertThat(firstVehicle.getParkedAt()).isNull();
        assertThat(secondVehicle.getParkingLot()).isNull();
        assertThat(secondVehicle.getParkedAt()).isNull();
        assertThat(firstLot.getOccupiedSpaces()).isEqualTo(1);
        assertThat(secondLot.getOccupiedSpaces()).isZero();
        verify(vehicleRepository).save(firstVehicle);
        verify(vehicleRepository).save(secondVehicle);
        verify(parkingRepository).save(firstLot);
        verify(parkingRepository).save(secondLot);
    }

    private ParkingLot parkingLot(String id, int occupiedSpaces) {
        return ParkingLot.builder()
                .parkingLotId(id)
                .capacity(5)
                .occupiedSpaces(occupiedSpaces)
                .costPerMinute(BigDecimal.ONE)
                .build();
    }

    private Vehicle vehicle(String licensePlate, ParkingLot parkingLot) {
        return Vehicle.builder()
                .licensePlate(licensePlate)
                .parkingLot(parkingLot)
                .parkedAt(LocalDateTime.now().minusMinutes(20))
                .build();
    }
}
