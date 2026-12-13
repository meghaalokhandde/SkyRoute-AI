package com.skyroute.ai.service;

import com.skyroute.ai.entity.Booking;
import com.skyroute.ai.entity.Flight;
import com.skyroute.ai.entity.User;
import com.skyroute.ai.repository.BookingRepository;
import com.skyroute.ai.repository.FlightRepository;
import com.skyroute.ai.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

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
                    "Number of seats must be greater than zero!"
            );
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found!"
                ));

        Flight flight = flightRepository.findByIdForUpdate(flightId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Flight not found!"
                ));

        if (!"SCHEDULED".equalsIgnoreCase(flight.getStatus())) {
            throw new IllegalArgumentException(
                    "This flight is not available for booking!"
            );
        }

        if (flight.getAvailableSeats() < numberOfSeats) {
            throw new IllegalArgumentException(
                    "Not enough seats available!"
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

    public java.util.List<Booking> getUserBookings(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found!"
                ));

        return bookingRepository.findByUserId(user.getId());
    }

    @Transactional(readOnly = true)
    public java.util.List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Transactional
    public void cancelBooking(Long bookingId, String email) {

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Booking not found!"
                ));

        if (!booking.getUser().getEmail().equalsIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "You are not allowed to cancel this booking!"
            );
        }

        if (!"CONFIRMED".equalsIgnoreCase(booking.getBookingStatus())) {
            throw new IllegalArgumentException(
                    "This booking is already cancelled!"
            );
        }

        Flight flight = flightRepository.findByIdForUpdate(
                booking.getFlight().getId()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Flight not found!"
        ));

        flight.setAvailableSeats(
                flight.getAvailableSeats() + booking.getNumberOfSeats()
        );

        booking.setBookingStatus("CANCELLED");

        flightRepository.save(flight);
        bookingRepository.save(booking);
    }
}