package com.javabuilder.backendservice.service.impl;

import com.javabuilder.backendservice.service.CookieService;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class CookieServiceImpl implements CookieService {
    @Override
    public Cookie createCookie(String name, String value) {
        Cookie refreshTokenCookie = new Cookie(name, value);
        refreshTokenCookie.setMaxAge((int) Duration
                .ofDays(30)
                .toSeconds());
        refreshTokenCookie.setSecure(false);
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setPath("/auth/refresh");
        return refreshTokenCookie;
    }
}

