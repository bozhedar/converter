package com.example.converter.converters;

import com.example.converter.exception.ConversionException;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
@Getter
public class TxtConverter extends FileConverter {
    private final Set<String> supportedFileExtensions = Set.of("txt");

    @Override
    public void convert(String fileName) {
        try (InputStream txtStream = readFromBucket(fileName)) {

            byte[] pdfData = convertToPdf(txtStream);

            String pdfFileName = fileName.replace(".txt", ".pdf");
            writeToBucket(pdfFileName, pdfData);


        } catch (Exception e) {
            throw new ConversionException("Conversion failed: " + fileName);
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
