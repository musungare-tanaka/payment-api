package com.paymnet.api.service;

import com.paymnet.api.dto.PaymentRequestDTO;
import com.paymnet.api.dto.PaymentResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PaymentService {

    PaymentResponseDTO initiatePayment(
            PaymentRequestDTO request,
            UUID clientApplicationId,
            String idempotencyKey
    );

    PaymentResponseDTO getPaymentById(
            UUID paymentId,
            UUID clientApplicationId
    );

    PaymentResponseDTO getPaymentByReference(
            String transactionReference,
            UUID clientApplicationId
    );

    Page<PaymentResponseDTO> getAllPayments(
            UUID clientApplicationId,
            Pageable pageable
    );
}