package com.skyroute.ai.service;

import com.skyroute.ai.entity.Flight;
import com.skyroute.ai.exception.ConflictException;
import com.skyroute.ai.exception.ResourceNotFoundException;
import com.skyroute.ai.repository.FlightRepository;
import com.skyroute.ai.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    private final BookingRepository bookingRepository;

    public FlightService(
            FlightRepository flightRepository,
            BookingRepository bookingRepository
    ) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
    }
    @Transactional
    public Flight addFlight(Flight flight) {

        validateFlight(flight, true);

        flight.setAvailableSeats(flight.getTotalSeats());

        return flightRepository.save(flight);
    }

    @Transactional(readOnly = true)
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Flight> getFlightById(Long id) {
        return flightRepository.findById(id);
    }

    @Transactional
    public Flight updateFlight(Long id, Flight updatedFlight) {

        Flight existingFlight = flightRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Flight not found with ID: " + id
                        ));

        validateFlight(updatedFlight, false);

        int bookedSeats = existingFlight.getTotalSeats()
                - existingFlight.getAvailableSeats();

        if (updatedFlight.getTotalSeats() < bookedSeats) {
            throw new ConflictException(
                    "Total seats cannot be less than already booked seats"
            );
        }

        existingFlight.setAirline(updatedFlight.getAirline().trim());
        existingFlight.setFlightNumber(updatedFlight.getFlightNumber().trim());
        existingFlight.setOrigin(updatedFlight.getOrigin().trim());
        existingFlight.setDestination(updatedFlight.getDestination().trim());
        existingFlight.setDepartureTime(updatedFlight.getDepartureTime());
        existingFlight.setArrivalTime(updatedFlight.getArrivalTime());

        existingFlight.setTotalSeats(updatedFlight.getTotalSeats());
        existingFlight.setAvailableSeats(
                updatedFlight.getTotalSeats() - bookedSeats
        );

        existingFlight.setPrice(updatedFlight.getPrice());
        existingFlight.setStatus(updatedFlight.getStatus().toUpperCase());

        return flightRepository.save(existingFlight);
    }

    @Transactional
    public void deleteFlight(Long id) {

        Flight flight = flightRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Flight not found with ID: " + id
                        ));

        if (!bookingRepository.findByFlightId(id).isEmpty()) {
            throw new ConflictException(
                    "Cannot delete this flight because bookings already exist"
            );
        }

        flightRepository.delete(flight);
    }

    private void validateFlight(Flight flight, boolean checkFutureDeparture) {

        if (flight.getOrigin() != null
                && flight.getDestination() != null
                && flight.getOrigin().trim()
                .equalsIgnoreCase(flight.getDestination().trim())) {

            throw new IllegalArgumentException(
                    "Origin and destination cannot be the same"
            );
        }

        if (flight.getDepartureTime() != null
                && flight.getArrivalTime() != null) {

            if (!flight.getArrivalTime().isAfter(flight.getDepartureTime())) {
                throw new IllegalArgumentException(
                        "Arrival time must be after departure time"
                );
            }

            if (checkFutureDeparture
                    && !flight.getDepartureTime().isAfter(LocalDateTime.now())) {

                throw new IllegalArgumentException(
                        "Departure time must be in the future"
                );
            }
        }

        if (flight.getAirline() != null) {
            flight.setAirline(flight.getAirline().trim());
        }

        if (flight.getFlightNumber() != null) {
            flight.setFlightNumber(flight.getFlightNumber().trim());
        }

        if (flight.getOrigin() != null) {
            flight.setOrigin(flight.getOrigin().trim());
        }

        if (flight.getDestination() != null) {
            flight.setDestination(flight.getDestination().trim());
        }

        if (flight.getStatus() != null) {
            flight.setStatus(flight.getStatus().toUpperCase());
        }
    }

    @Transactional(readOnly = true)
    public List<Flight> searchFlights(
            String origin,
            String destination,
            LocalDate departureDate
    ) {

        LocalDateTime startDate = departureDate.atStartOfDay();
        LocalDateTime endDate = departureDate.plusDays(1).atStartOfDay();

        return flightRepository
                .findByOriginIgnoreCaseAndDestinationIgnoreCaseAndDepartureTimeBetweenAndStatusAndAvailableSeatsGreaterThanOrderByPriceAsc(
                        origin, destination, startDate, endDate,
                        "SCHEDULED", 0
                );
    }

    @Transactional(readOnly = true)
    public List<Flight> searchFlightsByDepartureTime(
            String origin,
            String destination,
            LocalDate departureDate
    ) {

        LocalDateTime startDate = departureDate.atStartOfDay();
        LocalDateTime endDate = departureDate.plusDays(1).atStartOfDay();

        return flightRepository
                .findByOriginIgnoreCaseAndDestinationIgnoreCaseAndDepartureTimeBetweenAndStatusAndAvailableSeatsGreaterThanOrderByDepartureTimeAsc(
                        origin, destination, startDate, endDate,
                        "SCHEDULED", 0
                );
    }
}