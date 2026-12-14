package com.card.service.adapter.kafka;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountMovementConsumerTest {

    @Test
    void consumePrintsReceivedPayload() {
        AccountMovementConsumer consumer = new AccountMovementConsumer();
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOut);

            consumer.consume("{\"accountId\":\"123\"}");
        } finally {
            System.setOut(originalOut);
        }

        assertEquals(
                "Evento de cuenta recibido: {\"accountId\":\"123\"}"
                        + System.lineSeparator(),
                output.toString(StandardCharsets.UTF_8)
        );
    }
}
