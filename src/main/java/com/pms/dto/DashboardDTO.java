package com.pms.dto;

import java.math.BigDecimal;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {
    // Counts
    private Long totalUsers;
    private Long totalOwners;
    private Long totalCustomers;
    private Long totalProperties;
    private Long availableProperties;
    private Long pendingApprovalProperties;
    private Long totalBookings;
    private Long pendingBookings;
    private Long confirmedBookings;
    private Long totalPayments;
    private BigDecimal totalRevenue;

    // Charts
    private Map<String, Long> propertiesByType;
    private Map<String, Long> propertiesByCity;
    private Map<String, Long> bookingsByMonth;
    private Map<String, BigDecimal> revenueByMonth;
}
