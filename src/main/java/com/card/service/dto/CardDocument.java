package com.card.service.dto;

import com.card.service.domain.CardType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "cards")
public record CardDocument(
        @Id String id,
        String customerId,
        String cardNumber,
        CardType type,
        BigDecimal availableAmount,
        String principalAccountId
) {
}
