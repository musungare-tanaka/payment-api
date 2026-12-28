package com.paymnet.api.dto;

import com.paymnet.api.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;

import java.math.BigDecimal;

@Data
public class PaymentRequestDTO {

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotBlank
    private String currency;

    @NotNull
    private PaymentMethod paymentMethod;

    private String phoneNumber;

    private String email;

    @NotBlank
    private String reference;

    @NotBlank
    private String description;

    public PaymentRequestDTO() {
    }

    public PaymentRequestDTO(BigDecimal amount,
                             String currency,
                             PaymentMethod paymentMethod,
                             String phoneNumber,
                             String email,
                             String reference,
                             String description) {

        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.reference = reference;
        this.description = description;
    }

}