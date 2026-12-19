
package com.skyroute.ai.service;

import com.skyroute.ai.entity.Flight;
import com.skyroute.ai.entity.Booking;
import com.skyroute.ai.exception.ConflictException;
import com.skyroute.ai.exception.ResourceNotFoundException;
import com.skyroute.ai.repository.BookingRepository;
import com.skyroute.ai.repository.FlightRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private FlightService flightService;

    private Flight flight;

    @BeforeEach
    void setUp() {

        flight = new Flight();

        flight.setId(1L);
        flight.setAirline("IndiGo");
        flight.setFlightNumber("6E204");
        flight.setOrigin("Delhi");
        flight.setDestination("Mumbai");

        flight.setDepartureTime(
                LocalDateTime.now().plusDays(2)
        );

        flight.setArrivalTime(
                LocalDateTime.now().plusDays(2).plusHours(2)
        );

        flight.setTotalSeats(100);
        flight.setAvailableSeats(100);
        flight.setPrice(new BigDecimal("5000"));
        flight.setStatus("SCHEDULED");
    }

    @Test
    void addFlightSuccessfully() {

        when(flightRepository.save(any(Flight.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Flight result = flightService.addFlight(flight);

        assertNotNull(result);
        assertEquals(100, result.getAvailableSeats());
        assertEquals("IndiGo", result.getAirline());

        verify(flightRepository).save(flight);
    }

    @Test
    void updateFlightSuccessfullyAndPreserveBookedSeats() {

        flight.setAvailableSeats(70);

        Flight updatedFlight = new Flight();

        updatedFlight.setAirline("Air India");
        updatedFlight.setFlightNumber("AI202");
        updatedFlight.setOrigin("Delhi");
        updatedFlight.setDestination("Mumbai");
        updatedFlight.setDepartureTime(
                LocalDateTime.now().plusDays(3)
        );
        updatedFlight.setArrivalTime(
                LocalDateTime.now().plusDays(3).plusHours(2)
        );
        updatedFlight.setTotalSeats(120);
        updatedFlight.setPrice(new BigDecimal("6000"));
        updatedFlight.setStatus("SCHEDULED");

        when(flightRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(flight));

        when(flightRepository.save(any(Flight.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Flight result = flightService.updateFlight(1L, updatedFlight);

        assertEquals(120, result.getTotalSeats());
        assertEquals(90, result.getAvailableSeats());
        assertEquals("Air India", result.getAirline());
    }

    @Test
    void updateFlightShouldRejectSeatsBelowBookedSeats() {

        flight.setAvailableSeats(70);

        Flight updatedFlight = new Flight();

        updatedFlight.setAirline("IndiGo");
        updatedFlight.setFlightNumber("6E204");
        updatedFlight.setOrigin("Delhi");
        updatedFlight.setDestination("Mumbai");
        updatedFlight.setDepartureTime(
                LocalDateTime.now().plusDays(3)
        );
        updatedFlight.setArrivalTime(
                LocalDateTime.now().plusDays(3).plusHours(2)
        );
        updatedFlight.setTotalSeats(20);
        updatedFlight.setPrice(new BigDecimal("5000"));
        updatedFlight.setStatus("SCHEDULED");

        when(flightRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(flight));

        assertThrows(
                ConflictException.class,
                () -> flightService.updateFlight(1L, updatedFlight)
        );

        verify(flightRepository, never()).save(any(Flight.class));
    }

    @Test
    void updateFlightShouldThrowWhenFlightDoesNotExist() {

        when(flightRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> flightService.updateFlight(999L, flight)
        );
    }

    @Test
    void deleteFlightShouldRejectFlightWithBookings() {

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(bookingRepository.findByFlightId(1L))
                .thenReturn(List.of(mock(Booking.class)));

        assertThrows(
                ConflictException.class,
                () -> flightService.deleteFlight(1L)
        );

        verify(flightRepository, never()).delete(any(Flight.class));
    }
}
