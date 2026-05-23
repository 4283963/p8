package com.parking.repository;

import com.parking.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);

    Optional<Reservation> findByLicensePlateAndStatusIn(
            String licensePlate,
            List<Reservation.ReservationStatus> statuses);

    List<Reservation> findBySpotId(Long spotId);

    List<Reservation> findByStatusIn(List<Reservation.ReservationStatus> statuses);
}
