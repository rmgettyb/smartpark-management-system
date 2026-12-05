package com.rmgetty.hitachi.hitachi_exam.service;

import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingCheckInCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotCheckOutCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingLotViewCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.request.ParkingRegistrationCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingCheckoutResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.ParkingLotResponseCommand;
import com.rmgetty.hitachi.hitachi_exam.dto.response.VehicleResponseDTO;

public interface ParkingService {

    ParkingLotResponseCommand register(ParkingRegistrationCommand command);

    VehicleResponseDTO checkIn(ParkingCheckInCommand command);

    ParkingCheckoutResponseCommand checkOut(ParkingLotCheckOutCommand command);
    ParkingLotResponseCommand view(ParkingLotViewCommand command);



}
