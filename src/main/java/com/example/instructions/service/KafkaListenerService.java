package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class KafkaListenerService {

    private final ObjectMapper objectMapper;
    private final TradeService tradeServie;

    @Value("${app.topics.inbound:instructions.inbound}")
    private String inboundTopic;

    public KafkaListenerService(ObjectMapper objectMapper, TradeService tradeServie) {
        this.objectMapper = objectMapper;
        this.tradeServie = tradeServie;
    }

    @KafkaListener(topics = "${app.topics.inbound:instructions.inbound}")
    public void onMessage(ConsumerRecord<String, String> record, @Payload String payload) {
        try {
            CanonicalTrade c = objectMapper.readValue(payload, CanonicalTrade.class);
            tradeServie.processCanonical(c);
        } catch (Exception e) {
            // In production, consider DLQ routing; keep logs free of raw PII
        }
    }
}

