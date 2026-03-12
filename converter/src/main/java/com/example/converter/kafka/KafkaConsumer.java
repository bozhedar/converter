package com.example.converter.kafka;

import com.example.converter.event.FileConversionEvent;
import com.example.converter.service.ConverterService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaConsumer {
    private final ConverterService converterService;

    @KafkaListener(topics = "${kafka.topics.pdf-converter-topic}", groupId = "${kafka.group_id}")
    public void consumeNonProcessedPath(FileConversionEvent dto) {
        converterService.handle(dto.filePath());
    }
}
