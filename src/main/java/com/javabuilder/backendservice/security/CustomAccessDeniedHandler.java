package com.javabuilder.backendservice.security;

import com.javabuilder.backendservice.exception.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;

@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler implements AccessDeniedHandler {
    private final JsonMapper jsonMapper;

    @Override
    public void handle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                       @NonNull AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setContentType("application/json");
        response.setStatus(HttpStatus.FORBIDDEN.value()); //403
        ErrorResponse errorResponse = ErrorResponse
                .builder()
                .code(HttpStatus.FORBIDDEN.name())
                .message("You are not allowed to access this resource")
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .validationErrors(new HashMap<>())
                .build();

        jsonMapper.writeValue(response.getWriter(), errorResponse);
    }
}
