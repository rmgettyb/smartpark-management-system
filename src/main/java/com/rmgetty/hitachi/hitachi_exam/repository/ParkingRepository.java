package com.rmgetty.hitachi.hitachi_exam.repository;

import com.rmgetty.hitachi.hitachi_exam.entity.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ParkingRepository extends JpaRepository<ParkingLot, String> {
}
