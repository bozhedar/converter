package com.example.converter.kafka;

import com.example.converter.event.ErrorEvent;
import com.example.converter.event.FileConversionEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaProducer {
    private final KafkaTemplate<Long, FileConversionEvent> kafkaTemplate;
    private final KafkaTemplate<Long, ErrorEvent> errorKafkaTemplate;

    public void sendToNonProcessedPath(FileConversionEvent event) {
        kafkaTemplate.send("${kafka.topics.non-processed-path-topic}", event);
    }

    public void sendToProcessedPath(FileConversionEvent event) {
        kafkaTemplate.send("${kafka.topics.processed-path-topic}", event);
    }

    public void sendToErrorTopic(ErrorEvent event) {
        errorKafkaTemplate.send("${kafka.topics.error-topic}", event);
    }

}
