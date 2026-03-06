package com.example.converter.kafka;

import com.example.converter.dto.PathDto;
import com.example.converter.service.ConverterService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaConsumer {
    private final ConverterService converterService;

    @KafkaListener(topics = "${kafka.topics.non-processed-path-topic}", groupId = "${kafka.group_id}")
    public void consumeNonProcessedPath(PathDto dto) {
        converterService.handle(dto.filePath());
    }
}
