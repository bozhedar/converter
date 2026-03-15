package com.example.converter.converters;

import com.example.converter.event.ErrorEvent;
import com.example.converter.event.FileConversionEvent;
import com.example.converter.kafka.KafkaProducer;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import io.minio.MinioClient;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
@Getter
@Slf4j
@RequiredArgsConstructor
public class TxtConverter implements Converter {
    private final Set<String> supportedFileExtensions = Set.of("txt");
    private final KafkaProducer kafkaProducer;
    private final MinioService minioService;

    @Override
    public void convert(String fileName) {
        String extension = FilenameUtils.getExtension(fileName);
        log.debug("Converting file extension: {}", extension);

        try (InputStream txtStream = minioService.readFromBucket(fileName)) {
            log.debug("Converting file stream: {}", fileName);
            byte[] pdfData = convertToPdf(txtStream);

            String pdfFileName = fileName.replace("." + extension, ".pdf");
            minioService.writeToBucket(pdfFileName, pdfData);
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

    private byte[] convertToPdf(InputStream txtStream) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Document pdfDoc = new Document(PageSize.A4);
        PdfWriter.getInstance(pdfDoc, outputStream);
        pdfDoc.open();

        String content = new String(txtStream.readAllBytes(), StandardCharsets.UTF_8);

        Font font = FontFactory.getFont(FontFactory.COURIER, 10);
        Paragraph paragraph = new Paragraph(content, font);
        paragraph.setSpacingAfter(5);

        pdfDoc.add(paragraph);
        pdfDoc.close();

        return outputStream.toByteArray();
    }
}
