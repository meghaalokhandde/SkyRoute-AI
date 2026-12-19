
package com.skyroute.ai;

import com.skyroute.ai.entity.Booking;
import com.skyroute.ai.entity.Flight;
import com.skyroute.ai.entity.User;
import com.skyroute.ai.exception.ConflictException;
import com.skyroute.ai.exception.ResourceNotFoundException;
import com.skyroute.ai.repository.BookingRepository;
import com.skyroute.ai.repository.FlightRepository;
import com.skyroute.ai.repository.UserRepository;
import com.skyroute.ai.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;

    private User user;
    private Flight flight;

    private final String EMAIL = "customer@test.com";
    private final Long FLIGHT_ID = 1L;
    private final Long BOOKING_ID = 10L;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail(EMAIL);

        flight = new Flight();
        flight.setId(FLIGHT_ID);
        flight.setAirline("IndiGo");
        flight.setFlightNumber("6E204");
        flight.setStatus("SCHEDULED");
        flight.setPrice(new BigDecimal("5000"));
        flight.setTotalSeats(100);
        flight.setAvailableSeats(80);
    }

    @Test
    void createBookingSuccessfully() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(flightRepository.findByIdForUpdate(FLIGHT_ID))
                .thenReturn(Optional.of(flight));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.createBooking(
                EMAIL, FLIGHT_ID, 2
        );

        assertNotNull(result);
        assertEquals(2, result.getNumberOfSeats());
        assertEquals(new BigDecimal("10000"), result.getTotalPrice());
        assertEquals("CONFIRMED", result.getBookingStatus());
        assertEquals(78, flight.getAvailableSeats());

        verify(flightRepository).save(flight);
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void createBookingShouldRejectInvalidSeatCount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(EMAIL, FLIGHT_ID, 0)
        );

        verifyNoInteractions(userRepository, flightRepository, bookingRepository);
    }

    @Test
    void createBookingShouldThrowWhenUserDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.createBooking(EMAIL, FLIGHT_ID, 2)
        );

        verifyNoInteractions(flightRepository, bookingRepository);
    }

    @Test
    void createBookingShouldThrowWhenFlightDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(flightRepository.findByIdForUpdate(FLIGHT_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.createBooking(EMAIL, FLIGHT_ID, 2)
        );

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBookingShouldRejectUnavailableFlight() {

        flight.setStatus("CANCELLED");

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(flightRepository.findByIdForUpdate(FLIGHT_ID))
                .thenReturn(Optional.of(flight));

        assertThrows(
                ConflictException.class,
                () -> bookingService.createBooking(EMAIL, FLIGHT_ID, 2)
        );

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBookingShouldRejectInsufficientSeats() {

        flight.setAvailableSeats(1);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(flightRepository.findByIdForUpdate(FLIGHT_ID))
                .thenReturn(Optional.of(flight));

        assertThrows(
                ConflictException.class,
                () -> bookingService.createBooking(EMAIL, FLIGHT_ID, 2)
        );

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void getUserBookingsSuccessfully() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        List<Booking> expectedBookings = List.of(new Booking());

        when(bookingRepository.findByUserId(user.getId()))
                .thenReturn(expectedBookings);

        List<Booking> result = bookingService.getUserBookings(EMAIL);

        assertEquals(1, result.size());
        assertSame(expectedBookings, result);
    }

    @Test
    void getAllBookingsSuccessfully() {

        List<Booking> expectedBookings = List.of(
                new Booking(),
                new Booking()
        );

        when(bookingRepository.findAll())
                .thenReturn(expectedBookings);

        List<Booking> result = bookingService.getAllBookings();

        assertEquals(2, result.size());
        assertSame(expectedBookings, result);
    }

    @Test
    void cancelBookingSuccessfully() {

        Booking booking = new Booking();
        booking.setId(BOOKING_ID);
        booking.setUser(user);
        booking.setFlight(flight);
        booking.setNumberOfSeats(2);
        booking.setBookingStatus("CONFIRMED");

        when(bookingRepository.findByIdForUpdate(BOOKING_ID))
                .thenReturn(Optional.of(booking));

        when(flightRepository.findByIdForUpdate(FLIGHT_ID))
                .thenReturn(Optional.of(flight));

        bookingService.cancelBooking(BOOKING_ID, EMAIL);

        assertEquals("CANCELLED", booking.getBookingStatus());
        assertEquals(82, flight.getAvailableSeats());

        verify(flightRepository).save(flight);
        verify(bookingRepository).save(booking);
    }

    @Test
    void cancelBookingShouldRejectUnauthorizedUser() {

        Booking booking = new Booking();
        booking.setId(BOOKING_ID);
        booking.setUser(user);
        booking.setFlight(flight);
        booking.setNumberOfSeats(2);
        booking.setBookingStatus("CONFIRMED");

        when(bookingRepository.findByIdForUpdate(BOOKING_ID))
                .thenReturn(Optional.of(booking));

        assertThrows(
                AccessDeniedException.class,
                () -> bookingService.cancelBooking(
                        BOOKING_ID, "another@test.com"
                )
        );

        verifyNoInteractions(flightRepository);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void cancelBookingShouldRejectAlreadyCancelledBooking() {

        Booking booking = new Booking();
        booking.setId(BOOKING_ID);
        booking.setUser(user);
        booking.setFlight(flight);
        booking.setNumberOfSeats(2);
        booking.setBookingStatus("CANCELLED");

        when(bookingRepository.findByIdForUpdate(BOOKING_ID))
                .thenReturn(Optional.of(booking));

        assertThrows(
                ConflictException.class,
                () -> bookingService.cancelBooking(BOOKING_ID, EMAIL)
        );

        verifyNoInteractions(flightRepository);
        verify(bookingRepository, never()).save(any());
    }
}
