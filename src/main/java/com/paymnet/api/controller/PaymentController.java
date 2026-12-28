package com.paymnet.api.controller;


import com.paymnet.api.dto.PaymentRequestDTO;
import com.paymnet.api.dto.PaymentResponseDTO;
import com.paymnet.api.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponseDTO> initiatePayment(
            @Valid @RequestBody PaymentRequestDTO request,
            @RequestAttribute("clientApplicationId")
            UUID clientApplicationId,
            @RequestHeader("Idempotency-Key")
            @NotBlank String idempotencyKey) {

        PaymentResponseDTO response =
                paymentService.initiatePayment(
                        request,
                        clientApplicationId,
                        idempotencyKey
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponseDTO> getPaymentById(
            @PathVariable UUID paymentId,
            @RequestAttribute("clientApplicationId")
            UUID clientApplicationId) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(
                        paymentId,
                        clientApplicationId
                )
        );
    }

    @GetMapping("/reference/{transactionReference}")
    public ResponseEntity<PaymentResponseDTO> getPaymentByReference(
            @PathVariable String transactionReference,
            @RequestAttribute("clientApplicationId")
            UUID clientApplicationId) {

        return ResponseEntity.ok(
                paymentService.getPaymentByReference(
                        transactionReference,
                        clientApplicationId
                )
        );
    }

    @GetMapping
    public ResponseEntity<Page<PaymentResponseDTO>> getAllPayments(
            @RequestAttribute("clientApplicationId")
            UUID clientApplicationId,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                paymentService.getAllPayments(
                        clientApplicationId,
                        pageable
                )
        );
    }
}