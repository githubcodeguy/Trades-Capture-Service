package com.example.instructions.service;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.util.concurrent.CompletableFuture;

@Component
public class KafkaPulisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.topics.outbound:instructions.outbound}")
    private String outboundTopic;

    public KafkaPulisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<RecordMetadata> publish(String key, String payload) {
        ListenableFuture<SendResult<String, String>> future =
                (ListenableFuture<SendResult<String, String>>) kafkaTemplate.send(outboundTopic, key, payload);

        CompletableFuture<RecordMetadata> cf = new CompletableFuture<>();
        future.addCallback(new ListenableFutureCallback<>() {
            @Override
            public void onSuccess(SendResult<String, String> result) {
                cf.complete(result.getRecordMetadata());
            }

            @Override
            public void onFailure(Throwable ex) {
                cf.completeExceptionally(ex);
            }
        });
        return cf;
    }
}


