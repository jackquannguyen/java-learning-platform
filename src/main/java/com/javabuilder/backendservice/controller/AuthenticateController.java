package com.javabuilder.backendservice.controller;

import com.javabuilder.backendservice.dto.request.AuthenticateRequest;
import com.javabuilder.backendservice.dto.request.RegisterUserRequest;
import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.AuthenticateResponse;
import com.javabuilder.backendservice.dto.response.RefreshTokenResponse;
import com.javabuilder.backendservice.dto.response.RegisterUserResponse;
import com.javabuilder.backendservice.service.AuthenticateService;
import com.javabuilder.backendservice.service.CookieService;
import com.javabuilder.backendservice.service.JwtService;
import com.javabuilder.backendservice.service.UserService;
import com.nimbusds.jose.JOSEException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticateController {
    private final AuthenticateService authenticateService;
    private final UserService userService;
    private final CookieService cookieService;
    private static final String REFRESH_TOKEN = "refresh_token";
    private final JwtService jwtService;

    //ApiResponse trả về Controller

    @PostMapping("/login")
    public ApiResponse<AuthenticateResponse> authenticate(
            @RequestBody @Valid AuthenticateRequest request,
            HttpServletResponse response) throws JOSEException, ParseException {
        ApiResponse<AuthenticateResponse> authResponse = authenticateService.authenticate(request);
        String refreshToken = authResponse
                .getData()
                .getRefreshToken();
        Cookie cookie = cookieService.createCookie(REFRESH_TOKEN, refreshToken);
        response.addCookie(cookie);
        return authResponse;
    }

    @PostMapping("/register")
    public ApiResponse<RegisterUserResponse> registerUser(@RequestBody @Valid RegisterUserRequest request) {
        return userService.registerUser(request);
    }

    @PostMapping("/refresh")
    public ApiResponse<RefreshTokenResponse> refreshToken(
            @CookieValue(REFRESH_TOKEN) String refreshToken) throws JOSEException, ParseException {
        return jwtService.refreshToken(refreshToken);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> performLogout(@CookieValue(REFRESH_TOKEN) String refreshToken,
                                           HttpServletResponse response) {
        ApiResponse<Void> logoutResult = jwtService.performLogout(refreshToken);
        Cookie deleteCookie = cookieService.deleteRefreshTokenCookie(REFRESH_TOKEN);
        response.addCookie(deleteCookie);
        return logoutResult;
    }
}
