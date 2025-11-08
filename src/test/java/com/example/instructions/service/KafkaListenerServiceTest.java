package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class KafkaListenerServiceTest {

    @Test
    void onMessage_parsesPayloadAndDelegatesToService() throws Exception {
        ObjectMapper mapper = mock(ObjectMapper.class);
        TradeService tradeServie = mock(TradeService.class);

        KafkaListenerService listener = new KafkaListenerService(mapper, tradeServie);

        CanonicalTrade c = new CanonicalTrade(
                "9876543210",
                "ABC123",
                "B",
                new BigDecimal("100000"),
                Instant.parse("2025-08-04T21:15:33Z")
        );

        when(mapper.readValue(any(String.class), eq(CanonicalTrade.class))).thenReturn(c);

        ConsumerRecord<String, String> record =
                new ConsumerRecord<>("instructions.inbound", 0, 0L, "key1", "{}");

        listener.onMessage(record, "{}");

        verify(mapper, times(1)).readValue(any(String.class), eq(CanonicalTrade.class));
        verify(tradeServie, times(1)).processCanonical(c);
    }
}

