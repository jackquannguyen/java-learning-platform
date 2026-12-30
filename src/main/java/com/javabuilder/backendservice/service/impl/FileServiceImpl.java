package com.javabuilder.backendservice.service.impl;

import com.javabuilder.backendservice.dto.request.FileUploadRequest;
import com.javabuilder.backendservice.dto.response.FileResponse;
import com.javabuilder.backendservice.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final S3Presigner s3Presigner;
    @Value("${aws.s3.region}")
    private String region;

    @Value("${aws.s3.bucket}")
    private String bucket;

    private final S3Client s3Client;

    public void uploadToS3(String presigned, File fileToPut,
                           String contentType) throws URISyntaxException {
        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder();
            HttpRequest request = requestBuilder
                    .uri(new URL(presigned).toURI())
                    .PUT(HttpRequest.BodyPublishers.ofFile(Path.of(fileToPut.toURI())))
                    .build();

            HttpClient httpClient = HttpClient.newHttpClient();
            httpClient.send(request, HttpResponse.BodyHandlers.discarding());

        } catch (InterruptedException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Communication in Microservices.pdf -> Communication in Microservices_djdfjkkjdfjkdfgjk.pdf
    @Override
    public FileResponse uploadFile(FileUploadRequest request) throws IOException {
        String key = generateS3Key(request.fileName());
        PutObjectRequest objectRequest = PutObjectRequest
                .builder()
                .bucket(bucket)
                .key(key)
                .contentType(request.contentType())
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest
                .builder()
                .signatureDuration(Duration.ofMinutes(30))
                .putObjectRequest(objectRequest)
                .build();

        PresignedPutObjectRequest presigned =
                s3Presigner.presignPutObject(presignRequest);

        return FileResponse
                .builder()
                .fileName(key)
                .presignedUrl(presigned
                        .url()
                        .toString())
                .contentType(request.contentType())
                .build();
    }

    private String generateS3Key(String originalFilename) {
        if (originalFilename == null || originalFilename.isEmpty()) {
            return UUID
                    .randomUUID()
                    .toString();
        }

        String fileName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
        String extensionFile = originalFilename.substring(originalFilename.lastIndexOf("."));

        return fileName + "_" + UUID.randomUUID() + extensionFile;
    }
}
