package com.pms.service;

import org.springframework.data.domain.Pageable;

import com.pms.dto.ApiResponse;
import com.pms.dto.BookingDTO;

public interface BookingService {
    BookingDTO createBooking(BookingDTO.CreateBookingRequest request, Long customerId);
    BookingDTO getBookingById(Long id);
    BookingDTO getBookingByNumber(String bookingNumber);
    ApiResponse.PagedResponse<BookingDTO> getCustomerBookings(Long customerId, Pageable pageable);
    ApiResponse.PagedResponse<BookingDTO> getOwnerBookings(Long ownerId, Pageable pageable);
    ApiResponse.PagedResponse<BookingDTO> getAllBookings(Pageable pageable);
    BookingDTO updateBookingStatus(Long id, BookingDTO.UpdateBookingStatusRequest request, Long userId);
    void cancelBooking(Long id, Long customerId);
}
