package com.skyroute.ai.controller;

import com.skyroute.ai.entity.Flight;
import com.skyroute.ai.service.FlightService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @PostMapping
    public ResponseEntity<Flight> addFlight(
            @Valid @RequestBody Flight flight) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(flightService.addFlight(flight));
    }

    @GetMapping
    public ResponseEntity<List<Flight>> getAllFlights() {
        return ResponseEntity.ok(flightService.getAllFlights());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Flight> getFlightById(@PathVariable Long id) {

        return flightService.getFlightById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Flight> updateFlight(
            @PathVariable Long id,
            @Valid @RequestBody Flight flight) {

        return ResponseEntity.ok(
                flightService.updateFlight(id, flight)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {

        flightService.deleteFlight(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Flight>> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam LocalDate departureDate,
            @RequestParam(defaultValue = "price") String sortBy
    ) {

        List<Flight> flights;

        if (sortBy.equalsIgnoreCase("departureTime")) {
            flights = flightService.searchFlightsByDepartureTime(
                    origin, destination, departureDate
            );
        } else {
            flights = flightService.searchFlights(
                    origin, destination, departureDate
            );
        }

        return ResponseEntity.ok(flights);
    }
}