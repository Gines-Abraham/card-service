package com.card.service.dto;

import com.card.service.domain.CardType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateCardRequest(
        @NotBlank String customerId,
        @NotNull CardType type,
        @DecimalMin("0.00") BigDecimal creditLimit,
        String principalAccountId
) {
}
