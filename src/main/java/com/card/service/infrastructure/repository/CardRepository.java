package com.card.service.infrastructure.repository;

import com.card.service.dto.CardDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CardRepository extends ReactiveMongoRepository<CardDocument, String> {

    Flux<CardDocument> findByCustomerId(String customerId);

    Mono<CardDocument> findByCardNumber(String cardNumber);
}
