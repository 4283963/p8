package com.parking.service;

import com.parking.dto.ParkingSpotDTO;
import com.parking.dto.TimeSlotDTO;
import com.parking.entity.ParkingSpot;
import com.parking.entity.TimeSlot;
import com.parking.repository.ParkingSpotRepository;
import com.parking.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParkingSpotService {

    private final ParkingSpotRepository parkingSpotRepository;
    private final TimeSlotRepository timeSlotRepository;

    @Transactional
    public ParkingSpotDTO createSpot(ParkingSpotDTO dto) {
        ParkingSpot spot = ParkingSpot.builder()
                .spotNumber(dto.getSpotNumber())
                .location(dto.getLocation())
                .ownerId(dto.getOwnerId())
                .pricePerHour(dto.getPricePerHour() != null ? dto.getPricePerHour() : 5.0)
                .build();
        return toDTO(parkingSpotRepository.save(spot));
    }

    @Transactional(readOnly = true)
    public List<ParkingSpotDTO> getSpotsByOwner(Long ownerId) {
        return parkingSpotRepository.findByOwnerId(ownerId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ParkingSpotDTO> getAllSpots() {
        return parkingSpotRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimeSlotDTO> getAvailableTimeSlots(Long spotId) {
        return timeSlotRepository.findByParkingSpotIdAndAvailableTrue(spotId)
                .stream()
                .map(this::toTimeSlotDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimeSlotDTO> getAvailableTimeSlotsByRange(Long spotId, 
                                                          LocalDateTime start, 
                                                          LocalDateTime end) {
        return timeSlotRepository.findAvailableSlotsBySpotIdAndTimeRange(spotId, start, end)
                .stream()
                .map(this::toTimeSlotDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public TimeSlotDTO addTimeSlot(Long spotId, TimeSlotDTO dto) {
        ParkingSpot spot = parkingSpotRepository.findById(spotId)
                .orElseThrow(() -> new RuntimeException("车位不存在"));

        TimeSlot timeSlot = TimeSlot.builder()
                .parkingSpot(spot)
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .available(true)
                .price(dto.getPrice() != null ? dto.getPrice() : spot.getPricePerHour())
                .build();

        return toTimeSlotDTO(timeSlotRepository.save(timeSlot));
    }

    @Transactional
    public void deleteTimeSlot(Long timeSlotId) {
        timeSlotRepository.deleteById(timeSlotId);
    }

    private ParkingSpotDTO toDTO(ParkingSpot spot) {
        return ParkingSpotDTO.builder()
                .id(spot.getId())
                .spotNumber(spot.getSpotNumber())
                .location(spot.getLocation())
                .ownerId(spot.getOwnerId())
                .pricePerHour(spot.getPricePerHour())
                .build();
    }

    private TimeSlotDTO toTimeSlotDTO(TimeSlot slot) {
        return TimeSlotDTO.builder()
                .id(slot.getId())
                .spotId(slot.getParkingSpot().getId())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .available(slot.getAvailable())
                .price(slot.getPrice())
                .build();
    }
}
