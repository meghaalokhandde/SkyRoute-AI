package com.skyroute.ai.controller;

import com.skyroute.ai.dto.BookingRequest;
import com.skyroute.ai.dto.BookingResponse;
import com.skyroute.ai.entity.Booking;
import com.skyroute.ai.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication
    ) {

        Booking booking = bookingService.createBooking(
                authentication.getName(),
                request.getFlightId(),
                request.getNumberOfSeats()
        );

        BookingResponse response = new BookingResponse(
                booking.getId(),
                booking.getUser().getFullName(),
                booking.getUser().getEmail(),
                booking.getFlight().getAirline(),
                booking.getFlight().getFlightNumber(),
                booking.getFlight().getOrigin(),
                booking.getFlight().getDestination(),
                booking.getNumberOfSeats(),
                booking.getTotalPrice(),
                booking.getBookingStatus(),
                booking.getBookingDate()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<java.util.List<BookingResponse>> getMyBookings(
            Authentication authentication
    ) {

        java.util.List<BookingResponse> bookings =
                bookingService.getUserBookings(authentication.getName())
                        .stream()
                        .map(booking -> new BookingResponse(
                                booking.getId(),
                                booking.getUser().getFullName(),
                                booking.getUser().getEmail(),
                                booking.getFlight().getAirline(),
                                booking.getFlight().getFlightNumber(),
                                booking.getFlight().getOrigin(),
                                booking.getFlight().getDestination(),
                                booking.getNumberOfSeats(),
                                booking.getTotalPrice(),
                                booking.getBookingStatus(),
                                booking.getBookingDate()
                        ))
                        .toList();

        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/all")
    public ResponseEntity<java.util.List<BookingResponse>> getAllBookings() {

        java.util.List<BookingResponse> bookings =
                bookingService.getAllBookings()
                        .stream()
                        .map(booking -> new BookingResponse(
                                booking.getId(),
                                booking.getUser().getFullName(),
                                booking.getUser().getEmail(),
                                booking.getFlight().getAirline(),
                                booking.getFlight().getFlightNumber(),
                                booking.getFlight().getOrigin(),
                                booking.getFlight().getDestination(),
                                booking.getNumberOfSeats(),
                                booking.getTotalPrice(),
                                booking.getBookingStatus(),
                                booking.getBookingDate()
                        ))
                        .toList();

        return ResponseEntity.ok(bookings);
    }

    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<String> cancelBooking(
            @PathVariable Long bookingId,
            Authentication authentication
    ) {

        bookingService.cancelBooking(
                bookingId,
                authentication.getName()
        );

        return ResponseEntity.ok("Booking cancelled successfully!");
    }
}