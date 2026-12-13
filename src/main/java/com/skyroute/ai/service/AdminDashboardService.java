
package com.skyroute.ai.service;

import com.skyroute.ai.dto.AdminDashboardStatsResponse;
import com.skyroute.ai.repository.BookingRepository;
import com.skyroute.ai.repository.FlightRepository;
import com.skyroute.ai.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDashboardService {

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public AdminDashboardService(
            FlightRepository flightRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository) {

        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardStatsResponse getDashboardStats() {

        long totalFlights = flightRepository.count();

        long totalBookings = bookingRepository.count();

        long totalCustomers = userRepository.countByRole("CUSTOMER");

        var totalRevenue =
                bookingRepository.getTotalRevenueByStatus("CONFIRMED");

        return new AdminDashboardStatsResponse(
                totalFlights,
                totalBookings,
                totalCustomers,
                totalRevenue
        );
    }
}
