package com.example.instructions.model;

import com.example.instructions.util.TradeTransformer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PlatformTradeJsonTest {

    private final ObjectMapper objectMapper = new ObjectMapper(); 

    @Test
    void serializesToExpectedJsonShape() throws Exception {
        CanonicalTrade c = new CanonicalTrade(
                "9876543210",
                "abc123",
                "Buy",
                new BigDecimal("100000"),
                Instant.parse("2025-08-04T21:15:33Z")
        );

        PlatformTrade platformTrade = TradeTransformer.toPlatform("ACCT123", c);

        String json = objectMapper.writeValueAsString(platformTrade);
        JsonNode root = objectMapper.readTree(json);

        assertEquals("ACCT123", root.get("platform_id").asText());

        JsonNode tradeNode = root.get("TRADE");
        assertNotNull(tradeNode);
        assertEquals("*****3210", tradeNode.get("account").asText());
        assertEquals("ABC123", tradeNode.get("security").asText());
        assertEquals("B", tradeNode.get("type").asText());
        assertEquals(100000, tradeNode.get("amount").asInt());
        assertEquals("2025-08-04T21:15:33Z", tradeNode.get("timestamp").asText());
    }
}




