package com.javabuilder.backendservice.service.impl;

import com.javabuilder.backendservice.dto.request.AuthenticateRequest;
import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.AuthenticateResponse;
import com.javabuilder.backendservice.entity.Token;
import com.javabuilder.backendservice.entity.User;
import com.javabuilder.backendservice.repository.RefreshTokenRepository;
import com.javabuilder.backendservice.service.AuthenticateService;
import com.javabuilder.backendservice.service.JwtService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;


@Service
@RequiredArgsConstructor
public class AuthenticateServiceImpl implements AuthenticateService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public ApiResponse<AuthenticateResponse> authenticate(
            AuthenticateRequest request) throws JOSEException, ParseException {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(request.getEmail(),
                request.getPassword());
        Authentication authenticate = authenticationManager.authenticate(authentication);
        User user = (User) authenticate.getPrincipal();

        assert user != null;
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getRoles());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        Date createDate = SignedJWT
                .parse(refreshToken)
                .getJWTClaimsSet()
                .getIssueTime();

        Date expiryDate = SignedJWT
                .parse(refreshToken)
                .getJWTClaimsSet()
                .getExpirationTime();

        refreshTokenRepository.save(Token
                .builder()
                .refreshToken(refreshToken)
                .createDate(createDate)
                .expiryDate(expiryDate)
                .isRevoked(false)
                .user(user)
                .build());

        return new ApiResponse<>("success", "Login success", AuthenticateResponse
                .builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .roles(user.getRoles())
                .build());
    }
}
