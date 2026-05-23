package com.parking.repository;

import com.parking.entity.PenaltyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PenaltyRecordRepository extends JpaRepository<PenaltyRecord, Long> {
    List<PenaltyRecord> findByLicensePlate(String licensePlate);
    List<PenaltyRecord> findByUserId(Long userId);
    List<PenaltyRecord> findByLicensePlateAndPaidFalse(String licensePlate);
}
