package com.javabuilder.backendservice.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.servlet.http.Cookie;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthenticateResponse {
    private String accessToken;
    @JsonIgnore
    private String refreshToken;
    private Set<String> roles;
}
