package com.example.converter.service;

import com.example.converter.converters.Converter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ConverterService {
    private final List<Converter> converters;

    public void handle(String path) {
        converters.stream()
                .filter(c -> c.isSupportedFileExtensions(path))
                .forEach(c -> c.convert(path));
    }


}
