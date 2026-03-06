package com.example.converter.kafka;

import com.example.converter.dto.PathDto;
import com.fasterxml.jackson.databind.JsonSerializer;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.LongSerializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.non-processed-path-topic}")
    private String nonProcessedPathTopic;
    @Value("${kafka.topics.processed-path-topic}")
    private String processedPathTopic;
    @Value("${kafka.server}")
    private String kafkaServer;

    @Bean
    public NewTopic nonProcessedPathTopic() {
        return new NewTopic(nonProcessedPathTopic, 1, (short) 1);
    }
    @Bean
    public NewTopic pdfProcessedPathTopic() {
        return new NewTopic(processedPathTopic, 1, (short) 1);
    }

    @Bean
    public Map<String, Object> producerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                kafkaServer);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                LongSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JsonSerializer.class);
        return props;
    }

    @Bean
    public ProducerFactory<Long, PathDto> producerFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    @Bean
    public KafkaTemplate<Long, PathDto> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
