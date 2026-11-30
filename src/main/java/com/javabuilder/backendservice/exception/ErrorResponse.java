package com.javabuilder.backendservice.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import java.util.Map;
import java.util.HashMap;
import java.time.Instant;
import java.util.List;
import java.util.ArrayList;


@RequiredArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ErrorResponse {
    private String code;
    private String message;
    private Instant timestamp;
    private String path;
    private Map<String, List<String>> validationErrors;
}