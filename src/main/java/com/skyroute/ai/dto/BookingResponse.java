
package com.skyroute.ai.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookingResponse {

    private Long bookingId;
    private String passengerName;
    private String passengerEmail;
    private String airline;
    private String flightNumber;
    private String origin;
    private String destination;
    private Integer numberOfSeats;
    private BigDecimal totalPrice;
    private String bookingStatus;
    private LocalDateTime bookingDate;

    public BookingResponse(
            Long bookingId,
            String passengerName,
            String passengerEmail,
            String airline,
            String flightNumber,
            String origin,
            String destination,
            Integer numberOfSeats,
            BigDecimal totalPrice,
            String bookingStatus,
            LocalDateTime bookingDate
    ) {
        this.bookingId = bookingId;
        this.passengerName = passengerName;
        this.passengerEmail = passengerEmail;
        this.airline = airline;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.numberOfSeats = numberOfSeats;
        this.totalPrice = totalPrice;
        this.bookingStatus = bookingStatus;
        this.bookingDate = bookingDate;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getPassengerEmail() {
        return passengerEmail;
    }

    public String getAirline() {
        return airline;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public Integer getNumberOfSeats() {
        return numberOfSeats;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }
}
