package com.paymnet.api.dto;

import com.paymnet.api.enums.PaymentMethod;
import com.paymnet.api.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDTO {

    private UUID id;

    private BigDecimal amount;

    private String currency;

    private PaymentMethod paymentMethod;

    private String reference;

    private String transactionReference;

    private String providerReference;

    private String paymentProvider;

    private PaymentStatus status;

    private Instant createdAt;

    private Instant updatedAt;

    private Instant completedAt;
}