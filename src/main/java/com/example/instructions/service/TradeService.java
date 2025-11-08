package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.TradeTransformer;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TradeService {

    private final KafkaPulisher kafkaPulisher;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Value("${app.platform-id:ACCT123}")
    private String platformId;

    private final Map<String, PlatformTrade> auditStore = new ConcurrentHashMap<>();

    public TradeService(KafkaPulisher kafkaPulisher, ObjectMapper objectMapper, Validator validator) {
        this.kafkaPulisher = kafkaPulisher;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    @PostConstruct
    void ready() {
        // startup hook
    }

    public void processCanonical(CanonicalTrade c) {
        var violations = validator.validate(c);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException("Validation failed: " + violations);
        }

        PlatformTrade p = TradeTransformer.toPlatform(platformId, c);
        String key = c.key();
        auditStore.put(key, p);

        try {
            String json = objectMapper.writeValueAsString(p);
            kafkaPulisher.publish(key, json); 
        } catch (Exception e) {
            throw new RuntimeException("Serialization error", e);
        }
    }

    public Map<String, PlatformTrade> getAuditStore() {
        return auditStore;
    }
}

