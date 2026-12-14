package com.card.service.infrastructure.service;

import com.card.service.domain.CardType;
import com.card.service.dto.CardDocument;
import com.card.service.dto.CreateCardRequest;
import com.card.service.infrastructure.repository.CardRepository;
import com.card.service.util.BusinessException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class CardService {

    private final CardRepository repository;

    public CardService(CardRepository repository) {
        this.repository = repository;
    }

    public Mono<CardDocument> create(
            CreateCardRequest request) {

        return Mono.defer(() -> {

            validate(request);

            CardDocument document = new CardDocument(
                    null,
                    request.customerId(),
                    UUID.randomUUID().toString(),
                    request.type(),
                    request.type() == CardType.CREDIT
                            ? request.creditLimit()
                            : BigDecimal.ZERO,
                    request.principalAccountId()
            );

            return repository.save(document);
        });
    }

    private void validate(CreateCardRequest request) {

        if (request.type() == CardType.CREDIT
                && (request.creditLimit() == null
                || request.creditLimit().signum() <= 0)) {

            throw new BusinessException(
                    "La tarjeta de crédito requiere una línea positiva"
            );
        }

        if (request.type() == CardType.DEBIT
                && (request.principalAccountId() == null
                || request.principalAccountId().isBlank())) {

            throw new BusinessException(
                    "La tarjeta de débito requiere una cuenta principal"
            );
        }
    }

    public Mono<CardDocument> findById(String id) {
        return repository.findById(id);
    }

    public Flux<CardDocument> findByCustomer(String customerId) {
        return repository.findByCustomerId(customerId);
    }
}
