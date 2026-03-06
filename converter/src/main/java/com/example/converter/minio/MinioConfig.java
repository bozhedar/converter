package com.example.converter.minio;

import com.example.converter.exception.MinioInitializationException;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class MinioConfig {
    @Value("${minio.buckets.pdf-bucket}")
    private String PDF_BUCKET_NAME;
    @Value("${minio.buckets.non-pdf-bucket}")
    private String NON_PDF_BUCKET_NAME;
    @Value("${minio.user}")
    private String username;
    @Value("${minio.password}")
    private String password;
    @Value("${minio.port}")
    private int port;

    @Bean
    public MinioClient minioClient(
    ) throws Exception {


        var minioClient = MinioClient.builder()
                .credentials(username, password)
                .endpoint("http://localhost:" + port)
                .build();

        minioClient.makeBucket(MakeBucketArgs.builder()
                .bucket(NON_PDF_BUCKET_NAME)
                .build());

        minioClient.makeBucket(MakeBucketArgs.builder()
                .bucket(PDF_BUCKET_NAME)
                .build());

        return minioClient;
    }

    @Bean
    public ApplicationRunner minioInitializer(MinioClient minioClient) {
        return args -> {
            ensureBucketExists(minioClient, PDF_BUCKET_NAME);
            ensureBucketExists(minioClient, NON_PDF_BUCKET_NAME);
        };
    }

    private void ensureBucketExists(MinioClient client, String bucketName) {
        try {
            boolean exists = client.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );

            if (!exists) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("Bucket '{}' created successfully", bucketName);
            } else {
                log.debug("Bucket '{}' already exists", bucketName);
            }
        } catch (Exception e) {
            log.error("Failed to ensure bucket '{}' exists", bucketName, e);
            throw new MinioInitializationException("Bucket initialization failed", e);
        }
    }
}
