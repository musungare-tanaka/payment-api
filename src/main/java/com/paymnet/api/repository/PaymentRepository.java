package com.paymnet.api.repository;

import com.paymnet.api.model.PaymentRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository
        extends JpaRepository<PaymentRequest, UUID> {

    Optional<PaymentRequest> findByIdAndClientApplicationId(
            UUID id,
            UUID clientApplicationId
    );

    Optional<PaymentRequest> findByTransactionReferenceAndClientApplicationId(
            String transactionReference,
            UUID clientApplicationId
    );

    Optional<PaymentRequest> findByClientApplicationIdAndIdempotencyKey(
            UUID clientApplicationId,
            String idempotencyKey
    );

    Page<PaymentRequest> findAllByClientApplicationId(
            UUID clientApplicationId,
            Pageable pageable
    );
}