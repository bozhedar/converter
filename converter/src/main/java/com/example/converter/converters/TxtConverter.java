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
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
@Getter
public class TxtConverter extends MinioService implements Converter {

    public TxtConverter(MinioClient minioClient, KafkaProducer kafkaProducer) {
        super(minioClient, kafkaProducer);
        this.supportedFileExtensions = Set.of("txt");
    }


    @Override
    public void convert(String fileName) {
        String extension = FilenameUtils.getExtension(fileName);

        if (supportedFileExtensions.contains(extension)) {
            try (InputStream txtStream = readFromBucket(fileName)) {

                byte[] pdfData = convertToPdf(txtStream);

                String pdfFileName = fileName.replace(".txt", ".pdf");
                writeToBucket(pdfFileName, pdfData);
                kafkaProducer.sendToProcessedPath(new FileConversionEvent(pdfFileName));

            } catch (Exception e) {
                kafkaProducer.sendToErrorTopic(new ErrorEvent(e.getMessage()));
            }
        }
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
