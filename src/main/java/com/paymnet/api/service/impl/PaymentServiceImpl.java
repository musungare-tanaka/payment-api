package com.paymnet.api.service.impl;

import com.paymnet.api.dto.PaymentRequestDTO;
import com.paymnet.api.dto.PaymentResponseDTO;
import com.paymnet.api.enums.PaymentStatus;
import com.paymnet.api.model.PaymentRequest;
import com.paymnet.api.repository.PaymentRepository;
import com.paymnet.api.service.PaymentService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public PaymentResponseDTO initiatePayment(
            PaymentRequestDTO request,
            UUID clientApplicationId,
            String idempotencyKey) {

        var existingPayment = paymentRepository
                .findByClientApplicationIdAndIdempotencyKey(
                        clientApplicationId,
                        idempotencyKey
                );

        if (existingPayment.isPresent()) {

            PaymentRequest existing = existingPayment.get();

            if (!matchesRequest(existing, request)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key already used for a different request"
                );
            }

            return convertToResponse(existing);
        }

        PaymentRequest payment = new PaymentRequest();

        payment.setClientApplicationId(clientApplicationId);
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPhoneNumber(request.getPhoneNumber());
        payment.setEmail(request.getEmail());
        payment.setReference(request.getReference());
        payment.setDescription(request.getDescription());

        payment.setTransactionReference(
                generateTransactionReference()
        );

        payment.setIdempotencyKey(idempotencyKey);
        payment.setPaymentProvider("PAYNOW");
        payment.setStatus(PaymentStatus.INITIATED);

        PaymentRequest savedPayment =
                paymentRepository.save(payment);

        return convertToResponse(savedPayment);
    }

    @Override
    public PaymentResponseDTO getPaymentById(
            UUID paymentId,
            UUID clientApplicationId) {

        PaymentRequest payment = paymentRepository
                .findByIdAndClientApplicationId(
                        paymentId,
                        clientApplicationId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));

        return convertToResponse(payment);
    }

    @Override
    public PaymentResponseDTO getPaymentByReference(
            String transactionReference,
            UUID clientApplicationId) {

        PaymentRequest payment = paymentRepository
                .findByTransactionReferenceAndClientApplicationId(
                        transactionReference,
                        clientApplicationId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));

        return convertToResponse(payment);
    }

    @Override
    public Page<PaymentResponseDTO> getAllPayments(
            UUID clientApplicationId,
            Pageable pageable) {

        return paymentRepository
                .findAllByClientApplicationId(
                        clientApplicationId,
                        pageable
                )
                .map(this::convertToResponse);
    }

    private String generateTransactionReference() {

        return "PAY-" + UUID.randomUUID();
    }

    private boolean matchesRequest(
            PaymentRequest payment,
            PaymentRequestDTO request) {

        return payment.getAmount().compareTo(request.getAmount()) == 0
                && Objects.equals(
                        payment.getCurrency(), request.getCurrency())
                && payment.getPaymentMethod() == request.getPaymentMethod()
                && Objects.equals(
                        payment.getReference(), request.getReference())
                && Objects.equals(
                        payment.getPhoneNumber(), request.getPhoneNumber())
                && Objects.equals(
                        payment.getEmail(), request.getEmail())
                && Objects.equals(
                        payment.getDescription(), request.getDescription());
    }

    private PaymentResponseDTO convertToResponse(
            PaymentRequest payment) {

        return PaymentResponseDTO.builder()
                .id(payment.getId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentMethod(payment.getPaymentMethod())
                .reference(payment.getReference())
                .transactionReference(payment.getTransactionReference())
                .providerReference(payment.getProviderReference())
                .paymentProvider(payment.getPaymentProvider())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .completedAt(payment.getCompletedAt())
                .build();
    }
}