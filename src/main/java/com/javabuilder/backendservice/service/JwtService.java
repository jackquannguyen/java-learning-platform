package com.javabuilder.backendservice.service;

import com.javabuilder.backendservice.dto.response.GeneratedToken;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.JWTClaimsSet;

import java.text.ParseException;
import java.util.Set;


public interface JwtService {
    GeneratedToken generateAccessToken(Long userId, Set<String> roles) throws JOSEException;

    GeneratedToken generateRefreshToken(Long userId) throws JOSEException;

    JWTClaimsSet validateRefreshToken(String refreshToken) throws ParseException, JOSEException;
}
