package com.example.converter.kafka;

import com.example.converter.dto.PathDto;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaProducer {
    private final KafkaTemplate<Long, PathDto> kafkaTemplate;

    public void sendToNonProcessedPath(PathDto dto) {
        kafkaTemplate.send("${kafka.topics.non-processed-path-topic}", dto);
    }

    public void sendToProcessedPath(PathDto dto) {
        kafkaTemplate.send("${kafka.topics.processed-path-topic}", dto);
    }
}
