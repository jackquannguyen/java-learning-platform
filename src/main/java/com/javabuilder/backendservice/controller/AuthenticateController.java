package com.javabuilder.backendservice.controller;

import com.javabuilder.backendservice.dto.request.AuthenticateRequest;
import com.javabuilder.backendservice.dto.request.RegisterUserRequest;
import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.AuthenticateResponse;
import com.javabuilder.backendservice.dto.response.RefreshTokenResponse;
import com.javabuilder.backendservice.dto.response.RegisterUserResponse;
import com.javabuilder.backendservice.service.AuthenticateService;
import com.javabuilder.backendservice.service.CookieService;
import com.nimbusds.jose.JOSEException;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticateController {
    private final AuthenticateService authenticateService;
    private final CookieService cookieService;
    private static final String REFRESH_TOKEN = "refresh_token";

    @PostMapping("/login")
    public ApiResponse<AuthenticateResponse> authenticate(
            @RequestBody @Valid AuthenticateRequest request,
            HttpServletResponse response) throws JOSEException, ParseException, MessagingException {
        var data = authenticateService.authenticate(request);
        String refreshToken = data.getRefreshToken();
        Cookie cookie = cookieService.createCookie(REFRESH_TOKEN, refreshToken);
        response.addCookie(cookie);
        return ApiResponse
                .<AuthenticateResponse>builder()
                .status("success")
                .message("Login success")
                .data(data)
                .build();
    }

    @PostMapping("/register")
    public ApiResponse<RegisterUserResponse> registerUser(
            @RequestBody @Valid RegisterUserRequest request) throws MessagingException {
        var data = authenticateService.registerUser(request);
        return ApiResponse
                .<RegisterUserResponse>builder()
                .status("success")
                .message("Register success")
                .data(data)
                .build();
    }

    @GetMapping("/verify-email")
    public ModelAndView verifyEmail(@RequestParam String token) {
        authenticateService.verifyEmailToken(token);
        return new ModelAndView("thymeleaf/email-confirm-success");
    }

    @PostMapping("/refresh")
    public ApiResponse<RefreshTokenResponse> refreshToken(
            @CookieValue(value = REFRESH_TOKEN, required = false) String refreshToken) throws JOSEException, ParseException {
        var data = authenticateService.refreshToken(refreshToken);
        return ApiResponse
                .<RefreshTokenResponse>builder()
                .status("success")
                .message("Refresh Token success")
                .data(data)
                .build();
    }

    @PostMapping("/logout")
    public ApiResponse<Void> performLogout(@CookieValue(value = REFRESH_TOKEN, required = false) String refreshToken,
                                           HttpServletResponse response) throws ParseException, JOSEException {
        try {
            authenticateService.performLogout(refreshToken);
        } finally {
            Cookie deleteCookie = cookieService.deleteRefreshTokenCookie(REFRESH_TOKEN);
            response.addCookie(deleteCookie);
        }
        return ApiResponse
                .<Void>builder()
                .status("success")
                .message("Logout success")
                .build();
    }
}
