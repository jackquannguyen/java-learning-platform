package com.javabuilder.backendservice.service;

import com.javabuilder.backendservice.dto.request.FileUploadRequest;
import com.javabuilder.backendservice.dto.response.FileResponse;

import java.io.IOException;

public interface FileService {

    FileResponse uploadFile(FileUploadRequest file) throws IOException;
}
