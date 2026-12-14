package com.card.service.dto;

import com.card.service.domain.CardType;

import java.math.BigDecimal;

public record Card(

        String id,
        String customerId,
        String cardNumber,
        CardType type,
        BigDecimal availableAmount,
        String principalAccountId

) {
}
