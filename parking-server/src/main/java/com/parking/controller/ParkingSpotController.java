package com.parking.controller;

import com.parking.dto.ParkingSpotDTO;
import com.parking.dto.TimeSlotDTO;
import com.parking.service.ParkingSpotService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/spots")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ParkingSpotController {

    private final ParkingSpotService parkingSpotService;

    @PostMapping
    public ResponseEntity<ParkingSpotDTO> createSpot(@RequestBody ParkingSpotDTO dto) {
        return ResponseEntity.ok(parkingSpotService.createSpot(dto));
    }

    @GetMapping
    public ResponseEntity<List<ParkingSpotDTO>> getAllSpots() {
        return ResponseEntity.ok(parkingSpotService.getAllSpots());
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<ParkingSpotDTO>> getSpotsByOwner(@PathVariable Long ownerId) {
        return ResponseEntity.ok(parkingSpotService.getSpotsByOwner(ownerId));
    }

    @GetMapping("/{spotId}/slots")
    public ResponseEntity<List<TimeSlotDTO>> getAvailableSlots(@PathVariable Long spotId) {
        return ResponseEntity.ok(parkingSpotService.getAvailableTimeSlots(spotId));
    }

    @GetMapping("/{spotId}/slots/search")
    public ResponseEntity<List<TimeSlotDTO>> searchAvailableSlots(
            @PathVariable Long spotId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(parkingSpotService.getAvailableTimeSlotsByRange(spotId, start, end));
    }

    @PostMapping("/{spotId}/slots")
    public ResponseEntity<TimeSlotDTO> addTimeSlot(@PathVariable Long spotId, @RequestBody TimeSlotDTO dto) {
        return ResponseEntity.ok(parkingSpotService.addTimeSlot(spotId, dto));
    }

    @DeleteMapping("/slots/{slotId}")
    public ResponseEntity<Void> deleteTimeSlot(@PathVariable Long slotId) {
        parkingSpotService.deleteTimeSlot(slotId);
        return ResponseEntity.ok().build();
    }
}
