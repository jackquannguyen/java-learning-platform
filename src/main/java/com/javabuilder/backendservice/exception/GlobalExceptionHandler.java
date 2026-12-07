package com.javabuilder.backendservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.HashMap;

import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.ArrayList;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(AppException ex, HttpServletRequest request) {
        ErrorCode errCode = ex.getErrorCode();
        ErrorResponse errResponse = new ErrorResponse(errCode.getCode(), errCode.getMessage(), Instant.now(),
                request.getRequestURI(), new HashMap<>());

        return ResponseEntity
                .status(errCode.getHttpStatus())
                .body(errResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex,
                                                                   HttpServletRequest request) {
        Map<String, List<String>> validationErrors = new HashMap<>();

        ex
                .getBindingResult()
                .getFieldErrors()
                .forEach(err -> {
                    String fieldName = err.getField();
                    String errorMessage = err.getDefaultMessage();

                    if (!validationErrors.containsKey(fieldName)) {
                        validationErrors.put(fieldName, new ArrayList<>());
                    }

                    validationErrors
                            .get(fieldName)
                            .add(errorMessage);
                });

        ErrorCode errCode = ErrorCode.VALIDATION_FAILED;
        ErrorResponse errResponse = new ErrorResponse(errCode.getCode(), errCode.getMessage(), Instant.now(),
                request.getRequestURI(), validationErrors);

        return ResponseEntity
                .status(errCode.getHttpStatus())
                .body(errResponse);
    }
}
