package com.example.converter.service;

import com.example.converter.converters.Converter;
import com.example.converter.kafka.KafkaProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConverterService {
    private final List<Converter> converters;

    public void handle(String path) {
        converters.forEach(c -> c.convert(path));
    }
}
