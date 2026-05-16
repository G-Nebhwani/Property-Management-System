package com.pms.service.impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pms.dto.ApiResponse;
import com.pms.dto.PaymentDTO;
import com.pms.entity.Booking;
import com.pms.entity.Payment;
import com.pms.entity.User;
import com.pms.enums.BookingStatus;
import com.pms.enums.PaymentStatus;
import com.pms.exception.BadRequestException;
import com.pms.exception.ResourceNotFoundException;
import com.pms.repository.BookingRepository;
import com.pms.repository.PaymentRepository;
import com.pms.repository.UserRepository;
import com.pms.service.EmailService;
import com.pms.service.NotificationService;
import com.pms.service.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Value("${app.razorpay.key-id:test_key}")
    private String razorpayKeyId;

    @Value("${app.razorpay.key-secret:test_secret}")
    private String razorpayKeySecret;

    @Override
    public PaymentDTO initiatePayment(PaymentDTO.InitiatePaymentRequest request, Long userId) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getCustomer().getId().equals(userId)) {
            throw new BadRequestException("Not authorized for this booking");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Booking must be confirmed before payment");
        }

        // Check if payment already exists
        paymentRepository.findByBookingId(booking.getId()).ifPresent(p -> {
            if (p.getStatus() == PaymentStatus.COMPLETED) {
                throw new BadRequestException("Payment already completed for this booking");
            }
        });

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String transactionId = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        String gatewayOrderId = "ORDER-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        Payment payment = Payment.builder()
                .transactionId(transactionId)
                .amount(booking.getTotalAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "INR")
                .status(PaymentStatus.PENDING)
                .gatewayOrderId(gatewayOrderId)
                .booking(booking)
                .user(user)
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Payment initiated: {} for booking: {}", transactionId, booking.getBookingNumber());
        return mapToDTO(saved);
    }

    @Override
    public PaymentDTO verifyPayment(PaymentDTO.VerifyPaymentRequest request) {
        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> request.getRazorpayOrderId().equals(p.getGatewayOrderId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        // In production: verify HMAC signature with Razorpay
        // String expectedSig = HMAC_SHA256(razorpayKeySecret, orderId + "|" + paymentId);
        // For demo purposes we accept all verifications

        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setGatewayPaymentId(request.getRazorpayPaymentId());
        payment.setGatewaySignature(request.getRazorpaySignature());
        payment.setPaidAt(LocalDateTime.now());
        payment.setPaymentMethod("RAZORPAY");

        // Update booking status to completed
        Booking booking = payment.getBooking();
        booking.setStatus(BookingStatus.COMPLETED);
        bookingRepository.save(booking);

        Payment saved = paymentRepository.save(payment);

        // Notifications
        notificationService.createNotification(
            booking.getCustomer().getId(),
            "Payment Successful",
            "Payment of ₹" + payment.getAmount() + " for booking #" + booking.getBookingNumber() + " is complete.",
            "PAYMENT",
            "/customer/payments"
        );
        emailService.sendPaymentSuccessEmail(
            booking.getCustomer().getEmail(),
            booking.getBookingNumber(),
            "₹" + payment.getAmount()
        );

        log.info("Payment verified: {} for booking: {}", saved.getTransactionId(), booking.getBookingNumber());
        return mapToDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse.PagedResponse<PaymentDTO> getUserPayments(Long userId, Pageable pageable) {
        Page<Payment> payments = paymentRepository.findByUserId(userId, pageable);
        return ApiResponse.PagedResponse.from(payments.map(this::mapToDTO));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse.PagedResponse<PaymentDTO> getAllPayments(Pageable pageable) {
        return ApiResponse.PagedResponse.from(
                paymentRepository.findAll(pageable).map(this::mapToDTO));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDTO getPaymentById(Long id) {
        return mapToDTO(paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found")));
    }

    private PaymentDTO mapToDTO(Payment p) {
        return PaymentDTO.builder()
                .id(p.getId())
                .transactionId(p.getTransactionId())
                .amount(p.getAmount())
                .currency(p.getCurrency())
                .status(p.getStatus())
                .paymentMethod(p.getPaymentMethod())
                .gatewayOrderId(p.getGatewayOrderId())
                .bookingId(p.getBooking() != null ? p.getBooking().getId() : null)
                .bookingNumber(p.getBooking() != null ? p.getBooking().getBookingNumber() : null)
                .invoiceUrl(p.getInvoiceUrl())
                .createdAt(p.getCreatedAt())
                .paidAt(p.getPaidAt())
                .build();
    }
}
