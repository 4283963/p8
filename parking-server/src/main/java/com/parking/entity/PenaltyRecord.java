package com.parking.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "penalty_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PenaltyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long reservationId;

    @Column(nullable = false)
    private String licensePlate;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Double penaltyAmount;

    @Column(nullable = false)
    private Integer overtimeMinutes;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime paidAt;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private Boolean paid;
}
