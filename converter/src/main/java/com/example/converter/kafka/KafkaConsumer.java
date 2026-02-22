package com.example.converter.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaConsumer {

    @KafkaListener(topics = "non-processed-path-topic", groupId = "file_path")
    public void consume(String message) {
        //TODO converter handle
    }
}
