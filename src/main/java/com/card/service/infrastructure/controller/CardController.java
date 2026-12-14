package com.card.service.infrastructure.controller;

import com.card.service.dto.CardDocument;
import com.card.service.dto.CreateCardRequest;
import com.card.service.infrastructure.service.CardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/cards")
public class CardController {

    private final CardService service;

    public CardController(CardService service) {
        this.service = service;
    }

    @PostMapping
    public Mono<ResponseEntity<CardDocument>> create(
            @Valid @RequestBody CreateCardRequest request) {

        return service.create(request)
                .map(card ->
                        ResponseEntity.status(HttpStatus.CREATED)
                                .body(card)
                );
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<CardDocument>> findById(
            @PathVariable String id) {

        return service.findById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public Flux<CardDocument> findByCustomer(
            @PathVariable String customerId) {

        return service.findByCustomer(customerId);
    }
}
