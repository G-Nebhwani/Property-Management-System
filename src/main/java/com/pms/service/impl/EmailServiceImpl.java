package com.pms.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.pms.entity.Booking;
import com.pms.service.EmailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async("asyncExecutor")
    @Override
    public void sendWelcomeEmail(String email, String name) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Welcome to Property Management System!");
            message.setText("Dear " + name + ",\n\nWelcome to PMS! Your account has been created successfully.\n\nBest Regards,\nPMS Team");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send welcome email to {}: {}", email, e.getMessage());
        }
    }

    @Async("asyncExecutor")
    @Override
    public void sendPasswordResetEmail(String email, String name, String token) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Password Reset Request - PMS");
            message.setText("Dear " + name + ",\n\nClick the link to reset your password:\n" +
                "http://localhost:3000/reset-password?token=" + token +
                "\n\nThis link expires in 24 hours.\n\nPMS Team");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send password reset email: {}", e.getMessage());
        }
    }

    @Async("asyncExecutor")
    @Override
    public void sendBookingConfirmationEmail(String email, Booking booking) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Booking Confirmation - " + booking.getBookingNumber());
            message.setText("Your booking " + booking.getBookingNumber() + " for " +
                booking.getProperty().getTitle() + " has been received. Visit date: " +
                booking.getVisitDate() + "\n\nPMS Team");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send booking confirmation email: {}", e.getMessage());
        }
    }

    @Async("asyncExecutor")
    @Override
    public void sendPropertyApprovedEmail(String email, String propertyTitle) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Property Approved - " + propertyTitle);
            message.setText("Your property '" + propertyTitle + "' has been approved and is now live!\n\nPMS Team");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send property approval email: {}", e.getMessage());
        }
    }

    @Async("asyncExecutor")
    @Override
    public void sendPaymentSuccessEmail(String email, String bookingNumber, String amount) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Payment Successful - " + bookingNumber);
            message.setText("Payment of " + amount + " for booking " + bookingNumber + " was successful!\n\nPMS Team");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send payment success email: {}", e.getMessage());
        }
    }
}
