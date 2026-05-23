package com.parking.dto;

import com.parking.entity.Reservation;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDTO {
    private Long id;
    private Long userId;
    private Long spotId;
    private Long timeSlotId;
    private String licensePlate;
    private Reservation.ReservationStatus status;
    private Double totalPrice;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime enterAt;
    private LocalDateTime exitAt;
}
