package com.skyroute.ai.service;

import com.skyroute.ai.entity.Booking;
import com.skyroute.ai.entity.Flight;
import com.skyroute.ai.entity.User;
import com.skyroute.ai.exception.ConflictException;
import com.skyroute.ai.exception.ResourceNotFoundException;

import com.skyroute.ai.repository.BookingRepository;
import com.skyroute.ai.repository.FlightRepository;
import com.skyroute.ai.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            FlightRepository flightRepository,
            UserRepository userRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Booking createBooking(
            String email,
            Long flightId,
            Integer numberOfSeats
    ) {

        if (numberOfSeats == null || numberOfSeats <= 0) {
            throw new IllegalArgumentException(
                    "Number of seats must be greater than zero"
            );
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        Flight flight = flightRepository.findByIdForUpdate(flightId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Flight not found")
                );

        if (!"SCHEDULED".equalsIgnoreCase(flight.getStatus())) {
            throw new ConflictException(
                    "This flight is not available for booking"
            );
        }

        if (flight.getAvailableSeats() < numberOfSeats) {
            throw new ConflictException(
                    "Not enough seats available"
            );
        }

        BigDecimal totalPrice = flight.getPrice()
                .multiply(BigDecimal.valueOf(numberOfSeats));

        flight.setAvailableSeats(
                flight.getAvailableSeats() - numberOfSeats
        );

        flightRepository.save(flight);

        Booking booking = new Booking();

        booking.setUser(user);
        booking.setFlight(flight);
        booking.setNumberOfSeats(numberOfSeats);
        booking.setTotalPrice(totalPrice);
        booking.setBookingStatus("CONFIRMED");

        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<Booking> getUserBookings(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        return bookingRepository.findByUserId(user.getId());
    }

    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Transactional
    public void cancelBooking(Long bookingId, String email) {

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found")
                );

        if (!booking.getUser().getEmail().equalsIgnoreCase(email)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not allowed to cancel this booking"
            );
        }

        if (!"CONFIRMED".equalsIgnoreCase(booking.getBookingStatus())) {
            throw new ConflictException(
                    "This booking is already cancelled"
            );
        }

        Flight flight = flightRepository.findByIdForUpdate(
                booking.getFlight().getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Flight not found")
        );

        int restoredSeats = flight.getAvailableSeats()
                + booking.getNumberOfSeats();

        if (restoredSeats > flight.getTotalSeats()) {
            throw new ConflictException(
                    "Seat availability is inconsistent. Cancellation cannot be completed"
            );
        }

        flight.setAvailableSeats(restoredSeats);
        booking.setBookingStatus("CANCELLED");

        flightRepository.save(flight);
        bookingRepository.save(booking);
    }
}