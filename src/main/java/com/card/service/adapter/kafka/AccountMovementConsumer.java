package com.card.service.adapter.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AccountMovementConsumer {

    @KafkaListener(
            topics = "account-movement-events",
            groupId = "card-service-group"
    )
    public void consume(String payload) {

        System.out.println(
                "Evento de cuenta recibido: " + payload
        );
    }
}
