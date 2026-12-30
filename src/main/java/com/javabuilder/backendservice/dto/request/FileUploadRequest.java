package com.javabuilder.backendservice.dto.request;

public record FileUploadRequest(
        String fileName,
        String contentType
) {
}
