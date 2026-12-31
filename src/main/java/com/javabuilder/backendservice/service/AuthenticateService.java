package com.javabuilder.backendservice.service;

import com.javabuilder.backendservice.dto.request.AuthenticateRequest;
import com.javabuilder.backendservice.dto.request.RegisterUserRequest;
import com.javabuilder.backendservice.dto.response.AuthenticateResponse;
import com.javabuilder.backendservice.dto.response.RefreshTokenResponse;
import com.javabuilder.backendservice.dto.response.RegisterUserResponse;
import com.nimbusds.jose.JOSEException;
import jakarta.mail.MessagingException;

import java.text.ParseException;

public interface AuthenticateService {
    AuthenticateResponse authenticate(
            AuthenticateRequest request) throws JOSEException, ParseException, MessagingException;

    RegisterUserResponse registerUser(RegisterUserRequest request) throws MessagingException;

    RefreshTokenResponse refreshToken(String refreshToken) throws JOSEException, ParseException;

    void performLogout(String refreshToken) throws ParseException, JOSEException;

    void verifyEmailToken(String token);
}
