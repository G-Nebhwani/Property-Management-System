package com.pms.service.impl;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pms.dto.ApiResponse;
import com.pms.dto.BookingDTO;
import com.pms.dto.PropertyDTO;
import com.pms.dto.UserDTO;
import com.pms.entity.Booking;
import com.pms.entity.Property;
import com.pms.entity.User;
import com.pms.enums.BookingStatus;
import com.pms.enums.PropertyStatus;
import com.pms.exception.BadRequestException;
import com.pms.exception.ResourceNotFoundException;
import com.pms.exception.UnauthorizedException;
import com.pms.repository.BookingRepository;
import com.pms.repository.PropertyRepository;
import com.pms.repository.UserRepository;
import com.pms.service.BookingService;
import com.pms.service.EmailService;
import com.pms.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Override
    public BookingDTO createBooking(BookingDTO.CreateBookingRequest request, Long customerId) {
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        if (property.getStatus() != PropertyStatus.AVAILABLE) {
            throw new BadRequestException("Property is not available for booking");
        }

        if (property.getOwner().getId().equals(customerId)) {
            throw new BadRequestException("You cannot book your own property");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        String bookingNumber = "PMS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Booking booking = Booking.builder()
                .bookingNumber(bookingNumber)
                .property(property)
                .customer(customer)
                .visitDate(request.getVisitDate())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalAmount(property.getPrice())
                .status(BookingStatus.PENDING)
                .customerNote(request.getCustomerNote())
                .build();

        Booking saved = bookingRepository.save(booking);

        // Notify owner
        notificationService.createNotification(
            property.getOwner().getId(),
            "New Booking Request",
            customer.getFullName() + " requested to visit your property: " + property.getTitle(),
            "BOOKING",
            "/owner/bookings/" + saved.getId()
        );
        emailService.sendBookingConfirmationEmail(customer.getEmail(), saved);

        return mapToBookingDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDTO getBookingById(Long id) {
        return mapToBookingDTO(bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDTO getBookingByNumber(String bookingNumber) {
        return mapToBookingDTO(bookingRepository.findByBookingNumber(bookingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse.PagedResponse<BookingDTO> getCustomerBookings(Long customerId, Pageable pageable) {
        Page<Booking> bookings = bookingRepository.findByCustomerId(customerId, pageable);
        return ApiResponse.PagedResponse.from(bookings.map(this::mapToBookingDTO));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse.PagedResponse<BookingDTO> getOwnerBookings(Long ownerId, Pageable pageable) {
        Page<Booking> bookings = bookingRepository.findByPropertyOwnerId(ownerId, pageable);
        return ApiResponse.PagedResponse.from(bookings.map(this::mapToBookingDTO));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse.PagedResponse<BookingDTO> getAllBookings(Pageable pageable) {
        return ApiResponse.PagedResponse.from(
            bookingRepository.findAll(pageable).map(this::mapToBookingDTO)
        );
    }

    @Override
    public BookingDTO updateBookingStatus(Long id, BookingDTO.UpdateBookingStatusRequest request, Long userId) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getProperty().getOwner().getId().equals(userId)) {
            throw new UnauthorizedException("Not authorized to update this booking");
        }

        booking.setStatus(request.getStatus());
        if (request.getOwnerNote() != null) {
			booking.setOwnerNote(request.getOwnerNote());
		}

        Booking saved = bookingRepository.save(booking);

        // Notify customer
        String msg = request.getStatus() == BookingStatus.CONFIRMED
            ? "Your booking for '" + booking.getProperty().getTitle() + "' has been confirmed!"
            : "Your booking for '" + booking.getProperty().getTitle() + "' has been updated to: " + request.getStatus();

        notificationService.createNotification(
            booking.getCustomer().getId(), "Booking Update", msg, "BOOKING",
            "/customer/bookings/" + booking.getId()
        );

        return mapToBookingDTO(saved);
    }

    @Override
    public void cancelBooking(Long id, Long customerId) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("Not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel a completed booking");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    private BookingDTO mapToBookingDTO(Booking booking) {
        BookingDTO dto = new BookingDTO();
        dto.setId(booking.getId());
        dto.setBookingNumber(booking.getBookingNumber());
        dto.setVisitDate(booking.getVisitDate());
        dto.setStartDate(booking.getStartDate());
        dto.setEndDate(booking.getEndDate());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setStatus(booking.getStatus());
        dto.setCustomerNote(booking.getCustomerNote());
        dto.setOwnerNote(booking.getOwnerNote());
        dto.setCreatedAt(booking.getCreatedAt());

        if (booking.getProperty() != null) {
            PropertyDTO pDto = new PropertyDTO();
            pDto.setId(booking.getProperty().getId());
            pDto.setTitle(booking.getProperty().getTitle());
            pDto.setCity(booking.getProperty().getCity());
            pDto.setPrice(booking.getProperty().getPrice());
            pDto.setPropertyType(booking.getProperty().getPropertyType());
            dto.setProperty(pDto);
        }

        if (booking.getCustomer() != null) {
            UserDTO uDto = new UserDTO();
            uDto.setId(booking.getCustomer().getId());
            uDto.setFullName(booking.getCustomer().getFullName());
            uDto.setEmail(booking.getCustomer().getEmail());
            uDto.setPhone(booking.getCustomer().getPhone());
            dto.setCustomer(uDto);
        }

        return dto;
    }
}
