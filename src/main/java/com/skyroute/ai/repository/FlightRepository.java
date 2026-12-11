package com.skyroute.ai.repository;

import com.skyroute.ai.entity.Flight;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findByOriginIgnoreCaseAndDestinationIgnoreCaseAndDepartureTimeBetweenAndStatusAndAvailableSeatsGreaterThanOrderByPriceAsc(
            String origin,
            String destination,
            LocalDateTime startDate,
            LocalDateTime endDate,
            String status,
            Integer availableSeats
    );

    List<Flight> findByOriginIgnoreCaseAndDestinationIgnoreCaseAndDepartureTimeBetweenAndStatusAndAvailableSeatsGreaterThanOrderByDepartureTimeAsc(
            String origin,
            String destination,
            LocalDateTime startDate,
            LocalDateTime endDate,
            String status,
            Integer availableSeats
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Flight f WHERE f.id = :id")
    Optional<Flight> findByIdForUpdate(@Param("id") Long id);
}