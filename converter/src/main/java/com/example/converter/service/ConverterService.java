package com.example.converter.service;

import com.example.converter.converters.Conversion;
import com.example.converter.converters.FileConverter;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConverterService {
    private List<FileConverter> converters;

    public void handle(String path) {
        String extension = FilenameUtils.getExtension(path);
        converters.forEach(c -> {
            if (c.getSupportedFileExtensions().contains(extension)) {
                c.convert(path);
            }
        });
    }
}
