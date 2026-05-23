package com.parking.service;

import com.parking.entity.*;
import com.parking.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OvertimeService {

    private final ReservationRepository reservationRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final PenaltyRecordRepository penaltyRecordRepository;
    private final BlacklistRepository blacklistRepository;

    private static final double PENALTY_RATE_PER_MINUTE = 0.5;
    private static final int GRACE_PERIOD_MINUTES = 15;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void checkOvertimeVehicles() {
        log.debug("开始扫描超时车辆...");
        
        List<Reservation> activeReservations = reservationRepository
                .findByStatusIn(List.of(
                        Reservation.ReservationStatus.CHECKED_IN,
                        Reservation.ReservationStatus.PAID
                ));

        for (Reservation reservation : activeReservations) {
            checkAndProcessOvertime(reservation);
        }
    }

    @Transactional
    public void checkAndProcessOvertime(Reservation reservation) {
        Optional<TimeSlot> timeSlotOpt = timeSlotRepository.findById(reservation.getTimeSlotId());
        if (timeSlotOpt.isEmpty()) {
            return;
        }

        TimeSlot timeSlot = timeSlotOpt.get();
        LocalDateTime expectedExitTime = timeSlot.getEndTime();
        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(expectedExitTime.plusMinutes(GRACE_PERIOD_MINUTES))) {
            return;
        }

        long overtimeMinutes = Duration.between(expectedExitTime, now).toMinutes();
        
        if (overtimeMinutes <= 0) {
            return;
        }

        double penaltyAmount = overtimeMinutes * PENALTY_RATE_PER_MINUTE;
        
        log.warn("发现超时车辆: 车牌={}, 超时={}分钟, 罚款=¥{}", 
                reservation.getLicensePlate(), overtimeMinutes, penaltyAmount);

        createPenaltyRecord(reservation, overtimeMinutes, penaltyAmount);
        addToBlacklist(reservation, penaltyAmount);

        reservation.setStatus(Reservation.ReservationStatus.COMPLETED);
        reservation.setExitAt(now);
        reservationRepository.save(reservation);
    }

    @Transactional
    public void createPenaltyRecord(Reservation reservation, long overtimeMinutes, double penaltyAmount) {
        PenaltyRecord penalty = PenaltyRecord.builder()
                .reservationId(reservation.getId())
                .licensePlate(reservation.getLicensePlate())
                .userId(reservation.getUserId())
                .penaltyAmount(penaltyAmount)
                .overtimeMinutes((int) overtimeMinutes)
                .reason("超时停车: 预约时段已过 " + overtimeMinutes + " 分钟")
                .createdAt(LocalDateTime.now())
                .paid(false)
                .build();
        
        penaltyRecordRepository.save(penalty);
        log.info("已创建罚款记录: 车牌={}, 罚款=¥{}", reservation.getLicensePlate(), penaltyAmount);
    }

    @Transactional
    public void addToBlacklist(Reservation reservation, double penaltyAmount) {
        Optional<Blacklist> existingBlacklist = blacklistRepository
                .findByLicensePlateAndActiveTrue(reservation.getLicensePlate());

        if (existingBlacklist.isPresent()) {
            Blacklist blacklist = existingBlacklist.get();
            blacklist.setUnpaidPenalty(blacklist.getUnpaidPenalty() + penaltyAmount);
            blacklist.setReason("累计超时未缴罚款");
            blacklistRepository.save(blacklist);
            log.info("更新黑名单记录: 车牌={}, 累计罚款=¥{}", 
                    reservation.getLicensePlate(), blacklist.getUnpaidPenalty());
        } else {
            Blacklist blacklist = Blacklist.builder()
                    .licensePlate(reservation.getLicensePlate())
                    .unpaidPenalty(penaltyAmount)
                    .reason("超时停车未支付罚款")
                    .createdAt(LocalDateTime.now())
                    .active(true)
                    .build();
            
            blacklistRepository.save(blacklist);
            log.warn("车辆已被加入黑名单: 车牌={}, 罚款=¥{}", 
                    reservation.getLicensePlate(), penaltyAmount);
        }
    }

    @Transactional(readOnly = true)
    public Optional<Blacklist> getActiveBlacklist(String licensePlate) {
        return blacklistRepository.findByLicensePlateAndActiveTrue(licensePlate.toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<Blacklist> getAllActiveBlacklist() {
        return blacklistRepository.findByActiveTrue();
    }

    @Transactional
    public boolean payPenalty(String licensePlate, double amount) {
        Optional<Blacklist> blacklistOpt = blacklistRepository
                .findByLicensePlateAndActiveTrue(licensePlate.toUpperCase());

        if (blacklistOpt.isEmpty()) {
            log.info("车牌 {} 无待支付罚款", licensePlate);
            return false;
        }

        Blacklist blacklist = blacklistOpt.get();
        
        if (amount < blacklist.getUnpaidPenalty()) {
            log.warn("支付金额不足: 需支付 ¥{}, 实际支付 ¥{}", 
                    blacklist.getUnpaidPenalty(), amount);
            return false;
        }

        List<PenaltyRecord> unpaidPenalties = penaltyRecordRepository
                .findByLicensePlateAndPaidFalse(licensePlate.toUpperCase());

        for (PenaltyRecord penalty : unpaidPenalties) {
            penalty.setPaid(true);
            penalty.setPaidAt(LocalDateTime.now());
            penaltyRecordRepository.save(penalty);
        }

        blacklist.setActive(false);
        blacklist.setUnpaidPenalty(0.0);
        blacklist.setResolvedAt(LocalDateTime.now());
        blacklistRepository.save(blacklist);

        log.info("车辆 {} 已缴纳罚款 ¥{}, 从黑名单移除", licensePlate, amount);
        return true;
    }

    @Transactional(readOnly = true)
    public List<PenaltyRecord> getPenaltiesByLicensePlate(String licensePlate) {
        return penaltyRecordRepository.findByLicensePlate(licensePlate.toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<PenaltyRecord> getUnpaidPenalties(String licensePlate) {
        return penaltyRecordRepository.findByLicensePlateAndPaidFalse(licensePlate.toUpperCase());
    }
}
