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
public class ImageConverter extends MinioService implements Converter {


    public ImageConverter(MinioClient minioClient, KafkaProducer kafkaProducer) {
        super(minioClient, kafkaProducer);
        this.supportedFileExtensions = Set.of("jpg", "png");
    }

    @Override
    public void convert(String fileName) {
        String extension = FilenameUtils.getExtension(fileName);

        if (supportedFileExtensions.contains(extension)) {
            try {
                byte[] imageData = minioClient.getObject(
                        GetObjectArgs.builder()
                                .bucket(sourceBucket)
                                .object(fileName)
                                .build()
                ).readAllBytes();

                Document document = new Document();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                PdfWriter.getInstance(document, outputStream);
                Image image = Image.getInstance(imageData);
                document.add(image);
                document.close();

                String pdfFileName = fileName.replace(extension, ".pdf");
                writeToBucket(pdfFileName, outputStream.toByteArray());

                kafkaProducer.sendToProcessedPath(new FileConversionEvent(pdfFileName));
            } catch (Exception e) {
                kafkaProducer.sendToErrorTopic(new ErrorEvent(e.getMessage()));
            }

        }
    }




}
