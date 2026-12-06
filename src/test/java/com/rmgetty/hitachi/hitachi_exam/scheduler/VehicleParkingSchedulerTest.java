package com.rmgetty.hitachi.hitachi_exam.scheduler;

import com.rmgetty.hitachi.hitachi_exam.service.VehicleParkingSchedulerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class VehicleParkingSchedulerTest {

    @Mock
    private VehicleParkingSchedulerService schedulerService;

    @InjectMocks
    private VehicleParkingScheduler scheduler;

    @Test
    void checkExpiredVehiclesDelegatesToService() {
        scheduler.checkExpiredVehicles();

        verify(schedulerService).removeExpiredVehicles();
    }
}
