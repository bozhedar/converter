package com.example.converter.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public  void sendToNonProcessedPath(String message) {
        kafkaTemplate.send("non-processed-path-topic", message);
    }

    public  void sendToProcessedPath(String message) {
        kafkaTemplate.send("processed-path-topic", message);
    }
}
