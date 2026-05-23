package com.parking.repository;

import com.parking.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    List<TimeSlot> findByParkingSpotIdAndAvailableTrue(Long parkingSpotId);

    @Query("SELECT ts FROM TimeSlot ts WHERE ts.parkingSpot.id = :spotId " +
           "AND ts.startTime >= :start AND ts.endTime <= :end AND ts.available = true")
    List<TimeSlot> findAvailableSlotsBySpotIdAndTimeRange(
            @Param("spotId") Long spotId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
