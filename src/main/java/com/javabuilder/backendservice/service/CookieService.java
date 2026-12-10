package com.javabuilder.backendservice.service;

import jakarta.servlet.http.Cookie;

public interface CookieService {
    Cookie createCookie(String name, String value);

    Cookie deleteRefreshTokenCookie(String name);
}
