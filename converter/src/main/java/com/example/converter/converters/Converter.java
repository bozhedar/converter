package com.example.converter.converters;

public interface Converter {
    void convert(String fileName);
    boolean isSupportedFileExtensions(String fileExtension);
}
