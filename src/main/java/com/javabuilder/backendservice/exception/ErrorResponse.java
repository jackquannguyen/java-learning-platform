package com.javabuilder.backendservice.exception;

import lombok.*;

import java.util.Map;
import java.time.Instant;
import java.util.List;

@RequiredArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class ErrorResponse {
    private String code;
    private String message;
    private Instant timestamp;
    private String path;
    private Map<String, List<String>> validationErrors;
}