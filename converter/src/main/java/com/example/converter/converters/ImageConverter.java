package com.example.converter.converters;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Getter
public class ImageConverter  extends FileConverter{
    private final Set<String> supportedFileExtensions = Set.of("jpg", "png");

    @Override
    public void convert(String fileName) {
        //TODO
    }
}
