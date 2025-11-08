package com.example.instructions.controller;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.service.TradeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TradeControllerTest {

    @Test
    void post_singleTrade_callsService() {
        TradeService service = mock(TradeService.class);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        TradeController controller = new TradeController(service, mapper);

        CanonicalTrade c = new CanonicalTrade(
                "9876543210",
                "ABC123",
                "B",
                new BigDecimal("100000"),
                Instant.parse("2025-08-04T21:15:33Z")
        );

        String result = controller.post(c);

        verify(service, times(1)).processCanonical(c);
        org.junit.jupiter.api.Assertions.assertEquals("Accepted", result);
    }

    @Test
    void upload_jsonFile_processesAllTrades() throws Exception {
        TradeService service = mock(TradeService.class);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        TradeController controller = new TradeController(service, mapper);

        CanonicalTrade c = new CanonicalTrade(
                "9876543210",
                "ABC123",
                "B",
                new BigDecimal("100000"),
                Instant.parse("2025-08-04T21:15:33Z")
        );
        String jsonArray = mapper.writeValueAsString(List.of(c));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "trades.json",
                "application/json",
                jsonArray.getBytes(StandardCharsets.UTF_8)
        );

        String result = controller.upload(file);

        verify(service, times(1)).processCanonical(any(CanonicalTrade.class));
        org.junit.jupiter.api.Assertions.assertEquals("JSON processed", result);
    }

    @Test
    void upload_csvFile_processesAllTrades() throws Exception {
        TradeService service = mock(TradeService.class);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        TradeController controller = new TradeController(service, mapper);

        String csv = "account_number,security_id,trade_type,amount,timestamp\n" +
                     "9876543210,ABC123,Buy,100000,2025-08-04T21:15:33Z\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "trades.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        String result = controller.upload(file);

        verify(service, times(1)).processCanonical(any(CanonicalTrade.class));
        org.junit.jupiter.api.Assertions.assertEquals("CSV processed", result);
    }
}


