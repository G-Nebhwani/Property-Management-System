package com.pms.service;

import com.pms.entity.Booking;

public interface EmailService {
    void sendWelcomeEmail(String email, String name);
    void sendPasswordResetEmail(String email, String name, String token);
    void sendBookingConfirmationEmail(String email, Booking booking);
    void sendPropertyApprovedEmail(String email, String propertyTitle);
    void sendPaymentSuccessEmail(String email, String bookingNumber, String amount);
}
