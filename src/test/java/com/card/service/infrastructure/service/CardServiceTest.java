package com.card.service.infrastructure.service;

import com.card.service.domain.CardType;
import com.card.service.dto.CardDocument;
import com.card.service.dto.CreateCardRequest;
import com.card.service.infrastructure.repository.CardRepository;
import com.card.service.util.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository repository;

    @InjectMocks
    private CardService service;

    @Test
    void createCreditCardSavesCardWithCreditLimit() {
        CreateCardRequest request = new CreateCardRequest(
                "customer-1",
                CardType.CREDIT,
                new BigDecimal("500.00"),
                null
        );
        when(repository.save(any(CardDocument.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        CardDocument result = service.create(request).block();

        ArgumentCaptor<CardDocument> captor = ArgumentCaptor.forClass(CardDocument.class);
        verify(repository).save(captor.capture());
        CardDocument savedCard = captor.getValue();
        assertEquals("customer-1", savedCard.customerId());
        assertEquals(CardType.CREDIT, savedCard.type());
        assertEquals(new BigDecimal("500.00"), savedCard.availableAmount());
        assertNotNull(UUID.fromString(savedCard.cardNumber()));
        assertEquals(savedCard, result);
    }

    @Test
    void createDebitCardSavesZeroAmountAndPrincipalAccount() {
        CreateCardRequest request = new CreateCardRequest(
                "customer-2",
                CardType.DEBIT,
                null,
                "account-2"
        );
        when(repository.save(any(CardDocument.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        CardDocument result = service.create(request).block();

        assertEquals(CardType.DEBIT, result.type());
        assertEquals(BigDecimal.ZERO, result.availableAmount());
        assertEquals("account-2", result.principalAccountId());
        verify(repository).save(result);
    }

    @Test
    void createCreditCardRejectsMissingOrNonPositiveLimit() {
        CreateCardRequest missingLimit = new CreateCardRequest(
                "customer-1", CardType.CREDIT, null, null
        );
        CreateCardRequest nonPositiveLimit = new CreateCardRequest(
                "customer-1", CardType.CREDIT, BigDecimal.ZERO, null
        );
        CreateCardRequest negativeLimit = new CreateCardRequest(
                "customer-1", CardType.CREDIT, new BigDecimal("-1.00"), null
        );

        assertThrows(BusinessException.class, () -> service.create(missingLimit).block());
        assertThrows(BusinessException.class, () -> service.create(nonPositiveLimit).block());
        assertThrows(BusinessException.class, () -> service.create(negativeLimit).block());
        verify(repository, never()).save(any(CardDocument.class));
    }

    @Test
    void createDebitCardRejectsMissingPrincipalAccount() {
        CreateCardRequest request = new CreateCardRequest(
                "customer-1", CardType.DEBIT, null, " "
        );

        assertThrows(BusinessException.class, () -> service.create(request).block());

        verify(repository, never()).save(any(CardDocument.class));
    }

    @Test
    void findByIdDelegatesToRepository() {
        CardDocument card = new CardDocument(
                "card-1", "customer-1", "number-1", CardType.DEBIT, BigDecimal.ZERO, "account-1"
        );
        when(repository.findById("card-1")).thenReturn(Mono.just(card));

        assertEquals(card, service.findById("card-1").block());

        verify(repository).findById("card-1");
    }

    @Test
    void findByCustomerDelegatesToRepository() {
        CardDocument card = new CardDocument(
                "card-1", "customer-1", "number-1", CardType.DEBIT, BigDecimal.ZERO, "account-1"
        );
        when(repository.findByCustomerId("customer-1")).thenReturn(Flux.just(card));

        assertEquals(card, service.findByCustomer("customer-1").blockFirst());

        verify(repository).findByCustomerId("customer-1");
    }
}
