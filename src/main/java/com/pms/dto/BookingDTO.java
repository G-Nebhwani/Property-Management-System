package com.pms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.pms.enums.BookingStatus;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingDTO {
    private Long id;
    private String bookingNumber;
    private PropertyDTO property;
    private UserDTO customer;
    private LocalDate visitDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private String customerNote;
    private String ownerNote;
    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateBookingRequest {
        @NotNull(message = "Property ID is required")
        private Long propertyId;

        @NotNull(message = "Visit date is required")
        @Future(message = "Visit date must be in the future")
        private LocalDate visitDate;

        private LocalDate startDate;
        private LocalDate endDate;
        private String customerNote;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateBookingStatusRequest {
        @NotNull
        private BookingStatus status;
        private String ownerNote;
    }
}
