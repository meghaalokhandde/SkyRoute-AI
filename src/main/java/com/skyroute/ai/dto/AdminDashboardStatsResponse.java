
package com.skyroute.ai.dto;

import java.math.BigDecimal;

public class AdminDashboardStatsResponse {

    private long totalFlights;
    private long totalBookings;
    private long totalCustomers;
    private BigDecimal totalRevenue;

    public AdminDashboardStatsResponse(
            long totalFlights,
            long totalBookings,
            long totalCustomers,
            BigDecimal totalRevenue) {

        this.totalFlights = totalFlights;
        this.totalBookings = totalBookings;
        this.totalCustomers = totalCustomers;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalFlights() {
        return totalFlights;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
