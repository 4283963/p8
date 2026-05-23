package com.parking.repository;

import com.parking.entity.Blacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface BlacklistRepository extends JpaRepository<Blacklist, Long> {
    Optional<Blacklist> findByLicensePlateAndActiveTrue(String licensePlate);
    List<Blacklist> findByActiveTrue();
    boolean existsByLicensePlateAndActiveTrue(String licensePlate);
}
