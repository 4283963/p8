package com.parking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationRequest {
    private Long userId;
    private Long spotId;
    private String licensePlate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<Long> timeSlotIds;
}
