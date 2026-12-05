package com.rmgetty.hitachi.hitachi_exam.scheduler;

import com.rmgetty.hitachi.hitachi_exam.service.VehicleParkingSchedulerService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VehicleParkingScheduler {

    private final VehicleParkingSchedulerService schedulerService;

    @Scheduled(fixedRate = 60000)
    public void checkExpiredVehicles() {
        schedulerService.removeExpiredVehicles();
    }
}
