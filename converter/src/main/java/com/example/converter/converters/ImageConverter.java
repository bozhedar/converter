package com.example.converter.converters;

import com.example.converter.event.ErrorEvent;
import com.example.converter.event.FileConversionEvent;
import com.example.converter.kafka.KafkaProducer;
import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.PdfWriter;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Set;

@Component
@Getter
@Slf4j
@RequiredArgsConstructor
public class ImageConverter implements Converter {
    private final Set<String> supportedFileExtensions = Set.of("jpg", "png");
    private final MinioService minioService;
    private final KafkaProducer kafkaProducer;

    @Override
    public void convert(String fileName) {
        String extension = FilenameUtils.getExtension(fileName);
        log.debug("Converting file: {}", fileName);

            try(InputStream inputStream = minioService.readFromBucket(fileName);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                Document document = new Document()) {

                byte[] imageData = inputStream.readAllBytes();
                log.debug("File read: {}", fileName);

                PdfWriter.getInstance(document, outputStream);
                Image image = Image.getInstance(imageData);
                document.open();
                document.add(image);

                String pdfFileName = fileName.replace("." + extension, ".pdf");
                minioService.writeToBucket(pdfFileName, outputStream.toByteArray());

                log.debug("Written file: {}", fileName);
                kafkaProducer.sendToProcessedPath(new FileConversionEvent(pdfFileName));
            } catch (Exception e) {
                log.error("Error while converting file extension: {}", e.getMessage());
                kafkaProducer.sendToErrorTopic(new ErrorEvent(e.getMessage()));
            }

    }

    @Override
    public boolean isSupportedFileExtensions(String fileExtension) {
        return supportedFileExtensions.contains(fileExtension);
    }

}
