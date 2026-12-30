package com.javabuilder.backendservice.controller;

import com.javabuilder.backendservice.dto.request.FileUploadRequest;
import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.FileResponse;
import com.javabuilder.backendservice.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    ApiResponse<FileResponse> uploadS3(@RequestBody FileUploadRequest file) throws IOException {
        return ApiResponse
                .<FileResponse>builder()
                .status("success")
                .message("File uploaded successfully")
                .data(fileService.uploadFile(file))
                .build();
    }
}
