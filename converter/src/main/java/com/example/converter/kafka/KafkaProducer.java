package com.example.converter.kafka;

import com.example.converter.event.ErrorEvent;
import com.example.converter.event.FileConversionEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaProducer {
    private final KafkaTemplate<Long, FileConversionEvent> kafkaTemplate;
    private final KafkaTemplate<Long, ErrorEvent> errorKafkaTemplate;
    @Value("${kafka.topics.success-converter-topic}")
    private String processedPathTopic;
    @Value("${kafka.topics.error-converter-topic}")
    private String errorTopic;

    public void sendToProcessedPath(FileConversionEvent event) {
        kafkaTemplate.send(processedPathTopic, event);
    }

    public void sendToErrorTopic(ErrorEvent event) {
        errorKafkaTemplate.send(errorTopic, event);
    }

}
