package com.parking.service;

import com.parking.dto.ReservationDTO;
import com.parking.dto.ReservationRequest;
import com.parking.entity.Reservation;
import com.parking.entity.TimeSlot;
import com.parking.entity.User;
import com.parking.repository.ReservationRepository;
import com.parking.repository.TimeSlotRepository;
import com.parking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReservationDTO createReservation(ReservationRequest request) {
        double totalPrice = 0.0;

        for (Long slotId : request.getTimeSlotIds()) {
            TimeSlot slot = timeSlotRepository.findById(slotId)
                    .orElseThrow(() -> new RuntimeException("时间段不存在: " + slotId));

            if (!slot.getAvailable()) {
                throw new RuntimeException("时间段已被预约: " + slotId);
            }

            slot.setAvailable(false);
            timeSlotRepository.save(slot);

            long hours = Math.max(1, Duration.between(slot.getStartTime(), slot.getEndTime()).toHours());
            totalPrice += hours * (slot.getPrice() != null ? slot.getPrice() : 5.0);
        }

        Reservation reservation = Reservation.builder()
                .userId(request.getUserId())
                .spotId(request.getSpotId())
                .timeSlotId(request.getTimeSlotIds().get(0))
                .licensePlate(request.getLicensePlate())
                .status(Reservation.ReservationStatus.PENDING)
                .totalPrice(totalPrice)
                .createdAt(LocalDateTime.now())
                .build();

        return toDTO(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationDTO confirmReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
        reservation.setStatus(Reservation.ReservationStatus.CONFIRMED);
        return toDTO(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationDTO payReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约不存在"));

        User user = userRepository.findById(reservation.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (user.getBalance() < reservation.getTotalPrice()) {
            throw new RuntimeException("余额不足，请充值");
        }

        user.setBalance(user.getBalance() - reservation.getTotalPrice());
        userRepository.save(user);

        reservation.setStatus(Reservation.ReservationStatus.PAID);
        reservation.setPaidAt(LocalDateTime.now());
        return toDTO(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public List<ReservationDTO> getReservationsByUser(Long userId) {
        return reservationRepository.findByUserId(userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ReservationDTO getReservation(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
    }

    @Transactional
    public ReservationDTO checkIn(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
        reservation.setStatus(Reservation.ReservationStatus.CHECKED_IN);
        reservation.setEnterAt(LocalDateTime.now());
        return toDTO(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationDTO checkOut(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
        reservation.setStatus(Reservation.ReservationStatus.COMPLETED);
        reservation.setExitAt(LocalDateTime.now());
        return toDTO(reservationRepository.save(reservation));
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    private ReservationDTO toDTO(Reservation reservation) {
        return ReservationDTO.builder()
                .id(reservation.getId())
                .userId(reservation.getUserId())
                .spotId(reservation.getSpotId())
                .timeSlotId(reservation.getTimeSlotId())
                .licensePlate(reservation.getLicensePlate())
                .status(reservation.getStatus())
                .totalPrice(reservation.getTotalPrice())
                .createdAt(reservation.getCreatedAt())
                .paidAt(reservation.getPaidAt())
                .enterAt(reservation.getEnterAt())
                .exitAt(reservation.getExitAt())
                .build();
    }
}
