package com.pms.service;

import org.springframework.data.domain.Pageable;

import com.pms.dto.ApiResponse;
import com.pms.dto.PaymentDTO;

public interface PaymentService {
    PaymentDTO initiatePayment(PaymentDTO.InitiatePaymentRequest request, Long userId);
    PaymentDTO verifyPayment(PaymentDTO.VerifyPaymentRequest request);
    ApiResponse.PagedResponse<PaymentDTO> getUserPayments(Long userId, Pageable pageable);
    ApiResponse.PagedResponse<PaymentDTO> getAllPayments(Pageable pageable);
    PaymentDTO getPaymentById(Long id);
}
