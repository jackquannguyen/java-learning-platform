package com.javabuilder.backendservice.service.impl;

import com.javabuilder.backendservice.common.TokenStatus;
import com.javabuilder.backendservice.dto.response.GeneratedToken;
import com.javabuilder.backendservice.exception.AppException;
import com.javabuilder.backendservice.exception.ErrorCode;
import com.javabuilder.backendservice.service.JwtService;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtServiceImpl implements JwtService {

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Override
    public GeneratedToken generateAccessToken(Long userId, Set<String> roles) {
        // 1. Header
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);

        // 2. Payload
        Date issueTimeVar = new Date();
        Date expirationTimeVar = Date.from(issueTimeVar
                .toInstant()
                .plus(30, ChronoUnit.MINUTES));
        JWTClaimsSet payload = new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .issueTime(issueTimeVar)
                .expirationTime(expirationTimeVar)
                .jwtID(UUID
                        .randomUUID()
                        .toString())
                .claim("typ", TokenStatus.ACCESS_TOKEN)
                .claim("role", roles)
                .build();

        // 3. Signature
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), payload);

        try {
            JWSSigner signer = new MACSigner(secretKey);
            signedJWT.sign(signer);
        } catch (JOSEException e) {
            throw new AppException(ErrorCode.TOKEN_GENERATE_FAILED);
        }

        return GeneratedToken
                .builder()
                .jwtId(payload.getJWTID())
                .createDate(issueTimeVar)
                .expiryDate(expirationTimeVar)
                .token(signedJWT.serialize())
                .build();
    }

    @Override
    public GeneratedToken generateRefreshToken(Long userId) {
        // 1. Header
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);

        // 2. Payload
        Date issueTimeVar = new Date();
        Date expirationTimeVar = Date.from(issueTimeVar
                .toInstant()
                .plus(30, ChronoUnit.DAYS));
        JWTClaimsSet payload = new JWTClaimsSet.Builder()
                .subject(String.valueOf(userId))
                .issueTime(issueTimeVar)
                .expirationTime(expirationTimeVar)
                .jwtID(UUID
                        .randomUUID()
                        .toString())
                .claim("typ", TokenStatus.REFRESH_TOKEN)
                .build();

        // 3. Signature
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), payload);

        try {
            JWSSigner signer = new MACSigner(secretKey);
            signedJWT.sign(signer);
        } catch (JOSEException e) {
            throw new AppException(ErrorCode.TOKEN_GENERATE_FAILED);
        }

        return GeneratedToken
                .builder()
                .jwtId(payload.getJWTID())
                .createDate(issueTimeVar)
                .expiryDate(expirationTimeVar)
                .token(signedJWT.serialize())
                .build();
    }

    @Override
    public JWTClaimsSet validateRefreshToken(String refreshToken) throws ParseException, JOSEException {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        SignedJWT signedJWT = SignedJWT.parse(refreshToken);
        JWTClaimsSet claimSet = signedJWT.getJWTClaimsSet();
        //Check type
        if (!TokenStatus.REFRESH_TOKEN
                .name()
                .equals(claimSet.getClaim("typ"))) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
        //Check expiration time
        Date expirationTime = claimSet.getExpirationTime();
        if (expirationTime == null || expirationTime.before(new Date())) {
            throw new AppException(ErrorCode.TOKEN_EXPIRED);
        }
        //Check signature
        JWSVerifier verifier = new MACVerifier(secretKey.getBytes(StandardCharsets.UTF_8));
        if (!signedJWT.verify(verifier)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
        return claimSet;
    }
}
