package com.parking.service;

import com.parking.entity.Blacklist;
import com.parking.entity.Reservation;
import com.parking.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GateService {

    private final ReservationRepository reservationRepository;
    private final OvertimeService overtimeService;

    @Transactional
    public Map<String, Object> verifyAndOpenGate(String licensePlate) {
        log.info("闸机验证请求 - 车牌: {}", licensePlate);

        Map<String, Object> response = new HashMap<>();
        String normalizedPlate = licensePlate.toUpperCase();

        Optional<Blacklist> blacklistOpt = overtimeService.getActiveBlacklist(normalizedPlate);
        if (blacklistOpt.isPresent()) {
            Blacklist blacklist = blacklistOpt.get();
            log.warn("车辆在黑名单中 - 车牌: {}, 未缴罚款: ¥{}", 
                    normalizedPlate, blacklist.getUnpaidPenalty());
            
            response.put("action", "DENY");
            response.put("message", String.format(
                    "该车辆已被列入黑名单，请先缴纳罚款 ¥%.2f", 
                    blacklist.getUnpaidPenalty()));
            response.put("blacklist", true);
            response.put("unpaidPenalty", blacklist.getUnpaidPenalty());
            response.put("reason", blacklist.getReason());
            return response;
        }

        Optional<Reservation> reservation = reservationRepository
                .findByLicensePlateAndStatusIn(
                        normalizedPlate,
                        Arrays.asList(
                                Reservation.ReservationStatus.CONFIRMED,
                                Reservation.ReservationStatus.PAID,
                                Reservation.ReservationStatus.CHECKED_IN
                        ));

        if (reservation.isPresent()) {
            Reservation r = reservation.get();

            if (r.getStatus() == Reservation.ReservationStatus.CHECKED_IN) {
                r.setStatus(Reservation.ReservationStatus.COMPLETED);
                r.setExitAt(LocalDateTime.now());
                reservationRepository.save(r);

                log.info("车辆出场 - 预约ID: {}, 车牌: {}", r.getId(), normalizedPlate);
                response.put("action", "OPEN_GATE");
                response.put("message", "闸机已开启");
                response.put("type", "EXIT");
                response.put("reservationId", r.getId());
            } else {
                r.setStatus(Reservation.ReservationStatus.CHECKED_IN);
                r.setEnterAt(LocalDateTime.now());
                reservationRepository.save(r);

                log.info("车辆入场 - 预约ID: {}, 车牌: {}", r.getId(), normalizedPlate);
                response.put("action", "OPEN_GATE");
                response.put("message", "闸机已开启");
                response.put("type", "ENTRY");
                response.put("reservationId", r.getId());
            }
        } else {
            log.warn("未找到有效预约 - 车牌: {}", normalizedPlate);
            response.put("action", "DENY");
            response.put("message", "未找到有效预约，请先预约车位");
        }

        return response;
    }

    public Map<String, Object> checkBlacklist(String licensePlate) {
        log.info("黑名单查询请求 - 车牌: {}", licensePlate);
        
        Map<String, Object> response = new HashMap<>();
        String normalizedPlate = licensePlate.toUpperCase();
        
        Optional<Blacklist> blacklistOpt = overtimeService.getActiveBlacklist(normalizedPlate);
        
        if (blacklistOpt.isPresent()) {
            Blacklist blacklist = blacklistOpt.get();
            response.put("blacklisted", true);
            response.put("licensePlate", normalizedPlate);
            response.put("unpaidPenalty", blacklist.getUnpaidPenalty());
            response.put("reason", blacklist.getReason());
            response.put("createdAt", blacklist.getCreatedAt().toString());
        } else {
            response.put("blacklisted", false);
            response.put("licensePlate", normalizedPlate);
        }
        
        return response;
    }
}
