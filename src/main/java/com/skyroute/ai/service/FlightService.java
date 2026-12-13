package com.skyroute.ai.service;

import com.skyroute.ai.entity.Flight;
import com.skyroute.ai.repository.FlightRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public Flight addFlight(Flight flight) {
        flight.setAvailableSeats(flight.getTotalSeats());
        return flightRepository.save(flight);
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public Optional<Flight> getFlightById(Long id) {
        return flightRepository.findById(id);
    }

    public void deleteFlight(Long id) {
        flightRepository.deleteById(id);
    }

    public List<Flight> searchFlights(
            String origin,
            String destination,
            LocalDate departureDate
    ) {
        LocalDateTime startDate = departureDate.atStartOfDay();
        LocalDateTime endDate = departureDate.plusDays(1).atStartOfDay();

        return flightRepository
                .findByOriginIgnoreCaseAndDestinationIgnoreCaseAndDepartureTimeBetweenAndStatusAndAvailableSeatsGreaterThanOrderByPriceAsc(
                        origin,
                        destination,
                        startDate,
                        endDate,
                        "SCHEDULED",
                        0
                );
    }

    public List<Flight> searchFlightsByDepartureTime(
            String origin,
            String destination,
            LocalDate departureDate
    ) {
        LocalDateTime startDate = departureDate.atStartOfDay();
        LocalDateTime endDate = departureDate.plusDays(1).atStartOfDay();

        return flightRepository
                .findByOriginIgnoreCaseAndDestinationIgnoreCaseAndDepartureTimeBetweenAndStatusAndAvailableSeatsGreaterThanOrderByDepartureTimeAsc(
                        origin,
                        destination,
                        startDate,
                        endDate,
                        "SCHEDULED",
                        0
                );
    }
}