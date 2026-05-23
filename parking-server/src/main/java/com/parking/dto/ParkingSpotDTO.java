package com.parking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSpotDTO {
    private Long id;
    private String spotNumber;
    private String location;
    private Long ownerId;
    private Double pricePerHour;
}
