package com.javabuilder.backendservice.service;

import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.RefreshTokenResponse;
import com.nimbusds.jose.JOSEException;
import org.springframework.security.core.GrantedAuthority;

import java.text.ParseException;
import java.util.Collection;
import java.util.Set;


public interface JwtService {
    String generateAccessToken(Long userId, Set<String> roles) throws JOSEException;

    String generateRefreshToken(Long userId) throws JOSEException;

    ApiResponse<RefreshTokenResponse> refreshToken(String refreshToken) throws JOSEException, ParseException;

    ApiResponse<Void> performLogout(String refreshToken);
}
