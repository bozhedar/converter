package com.example.converter.kafka;

import com.example.converter.event.FileConversionEvent;
import com.example.converter.service.ConverterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumer {
    private final ConverterService converterService;

    @KafkaListener(topics = "${kafka.topics.pdf-converter-topic}", groupId = "${kafka.group_id}")
    public void consumeNonProcessedPath(FileConversionEvent dto) {
        log.debug("Received non-processed path event: {}", dto.filePath());
        converterService.handle(dto.filePath());
    }
}
