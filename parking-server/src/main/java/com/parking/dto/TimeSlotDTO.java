package com.parking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeSlotDTO {
    private Long id;
    private Long spotId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean available;
    private Double price;
}
