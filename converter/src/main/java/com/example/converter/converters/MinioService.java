package com.example.converter.converters;

import com.example.converter.kafka.KafkaProducer;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Set;

@RequiredArgsConstructor
@Getter
public abstract class MinioService {
    protected Set<String> supportedFileExtensions;
    @Value("${minio.buckets.non-pdf-bucket}")
    protected String sourceBucket;
    @Value("${minio.buckets.pdf-bucket}")
    protected String targetBucket;
    protected final MinioClient minioClient;
    protected final KafkaProducer kafkaProducer;

    protected InputStream readFromBucket(String objectName) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(sourceBucket)
                        .object(objectName)
                        .build()
        );
    }

    protected void writeToBucket(String objectName, byte[] data) throws Exception {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(targetBucket)
                        .object(objectName)
                        .stream(new ByteArrayInputStream(data), data.length, -1)
                        .contentType("application/pdf")
                        .build()
        );
    }

}
