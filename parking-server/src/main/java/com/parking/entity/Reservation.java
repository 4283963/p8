package com.parking.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long spotId;

    @Column(nullable = false)
    private Long timeSlotId;

    @Column(nullable = false)
    private String licensePlate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    @Column(nullable = false)
    private Double totalPrice;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime paidAt;

    @Column
    private LocalDateTime enterAt;

    @Column
    private LocalDateTime exitAt;

    public enum ReservationStatus {
        PENDING,
        CONFIRMED,
        PAID,
        CHECKED_IN,
        COMPLETED,
        CANCELLED
    }
}
