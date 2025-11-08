package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TradeServieTest {

    @Test
    void processCanonical_validTrade_storesAndPublishes() throws Exception {
        KafkaPulisher kafkaPulisher = mock(KafkaPulisher.class);

        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule());

        Validator validator = mock(Validator.class);

        when(validator.validate(any(CanonicalTrade.class)))
                .thenReturn(Collections.<ConstraintViolation<CanonicalTrade>>emptySet());
        when(kafkaPulisher.publish(any(), any())).thenReturn(null);

        TradeService service = new TradeService(kafkaPulisher, objectMapper, validator);
        var field = TradeService.class.getDeclaredField("platformId");
        field.setAccessible(true);
        field.set(service, "ACCT123");

        CanonicalTrade c = new CanonicalTrade(
                "9876543210",
                "ABC123",
                "B",
                new BigDecimal("100000"),
                Instant.parse("2025-08-04T21:15:33Z")
        );

        service.processCanonical(c);

        assertTrue(service.getAuditStore().size() == 1);
        PlatformTrade stored = service.getAuditStore().values().iterator().next();
        assertEquals("ACCT123", stored.getPlatformId());

        verify(kafkaPulisher, times(1)).publish(any(), any());
    }

    private static void assertEquals(Object expected, Object actual) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual);
    }
}



