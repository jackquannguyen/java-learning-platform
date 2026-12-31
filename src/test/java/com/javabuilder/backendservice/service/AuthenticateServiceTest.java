package com.javabuilder.backendservice.service;

import com.javabuilder.backendservice.common.UserStatus;
import com.javabuilder.backendservice.dto.request.AuthenticateRequest;
import com.javabuilder.backendservice.dto.response.AuthenticateResponse;
import com.javabuilder.backendservice.dto.response.GeneratedToken;
import com.javabuilder.backendservice.entity.User;
import com.javabuilder.backendservice.repository.RedisRepository;
import com.javabuilder.backendservice.repository.RoleRepository;
import com.javabuilder.backendservice.repository.UserRepository;
import com.javabuilder.backendservice.service.impl.AuthenticateServiceImpl;
import com.nimbusds.jose.JOSEException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class AuthenticateServiceTest {
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private RedisRepository redisRepository;
    @Mock
    private EmailService emailService;
    @InjectMocks
    private AuthenticateServiceImpl authenticateServiceImpl;

    @Nested
    class Authenticate {
        @Test
        void shouldReturnTokenWhenAuthenticationSucceeds() throws JOSEException {
            AuthenticateRequest request = AuthenticateRequest
                    .builder()
                    .email("quan@gmail.com")
                    .build();

            User user =
                    User
                            .builder()
                            .id(1L)
                            .email("quan@gmail.com")
                            .userHasRoles(Set.of())
                            .userStatus(UserStatus.ACTIVE)
                            .build();

            Authentication authentication = new UsernamePasswordAuthenticationToken(user, null);

            when(authenticationManager
                    .authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);

            GeneratedToken accessToken = GeneratedToken
                    .builder()
                    .jwtId("acc_123")
                    .token("access_token_123")
                    .build();

            GeneratedToken refreshToken = GeneratedToken
                    .builder()
                    .jwtId("ref_123")
                    .token("refresh_token_123")
                    .expiryDate(Date.from(Instant
                            .now()
                            .plusSeconds(3600)))
                    .build();

            when(jwtService
                    .generateAccessToken(user.getId(), user.getRoles()))
                    .thenReturn(accessToken);

            when(jwtService
                    .generateRefreshToken(user.getId()))
                    .thenReturn(refreshToken);

            AuthenticateResponse response = authenticateServiceImpl.authenticate(request);

            assertEquals(accessToken.getToken(), response.getAccessToken());
            assertEquals(refreshToken.getToken(), response.getRefreshToken());
        }

        @Test
        void shouldSaveRefreshTokenInRedis() {
        }

        @Test
        void shouldSendLoginEmail() {
        }

        @Test
        void shouldNotGenerateTokenWhenValidationFails() {
        }

        @Test
        void shouldNotSaveRefreshTokenWhenTokenGenerationFails() {
        }

        @Test
        void shouldNotSendEmailWhenRedisSaveFails() {
        }
    }
}
