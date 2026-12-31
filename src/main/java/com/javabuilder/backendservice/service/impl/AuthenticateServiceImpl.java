package com.javabuilder.backendservice.service.impl;

import com.javabuilder.backendservice.common.RoleName;
import com.javabuilder.backendservice.common.UserStatus;
import com.javabuilder.backendservice.dto.request.AuthenticateRequest;
import com.javabuilder.backendservice.dto.request.RegisterUserRequest;
import com.javabuilder.backendservice.dto.response.AuthenticateResponse;
import com.javabuilder.backendservice.dto.response.GeneratedToken;
import com.javabuilder.backendservice.dto.response.RefreshTokenResponse;
import com.javabuilder.backendservice.dto.response.RegisterUserResponse;
import com.javabuilder.backendservice.entity.*;
import com.javabuilder.backendservice.exception.AppException;
import com.javabuilder.backendservice.exception.ErrorCode;
import com.javabuilder.backendservice.repository.RedisRepository;
import com.javabuilder.backendservice.repository.RoleRepository;
import com.javabuilder.backendservice.repository.UserRepository;
import com.javabuilder.backendservice.repository.VerificationEmailRepository;
import com.javabuilder.backendservice.service.AuthenticateService;
import com.javabuilder.backendservice.service.EmailService;
import com.javabuilder.backendservice.service.JwtService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class AuthenticateServiceImpl implements AuthenticateService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RedisRepository redisRepository;
    private final EmailService emailService;
    private final VerificationEmailRepository verificationEmailRepository;

    @Override
    public AuthenticateResponse authenticate(AuthenticateRequest request) throws JOSEException {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(request.getEmail(),
                request.getPassword());
        Authentication authenticate = authenticationManager.authenticate(authentication);
        User user = (User) authenticate.getPrincipal();

        if (!user
                .getUserStatus()
                .equals(UserStatus.ACTIVE)) {
            throw new AppException(ErrorCode.USER_NOT_ACTIVE);
        }

        GeneratedToken generatedAccessToken = jwtService.generateAccessToken(user.getId(), user.getRoles());
        GeneratedToken generateRefreshToken = jwtService.generateRefreshToken(user.getId());
        long ttl = Duration
                .between(
                        Instant.now(),
                        generateRefreshToken
                                .getExpiryDate()
                                .toInstant()
                )
                .toSeconds();

        redisRepository.save(RedisToken
                .builder()
                .jwtId(generateRefreshToken.getJwtId()) //refresh
                .timeToLive(ttl)
                .isRevoked(false)
                .build());

        emailService.sendLoginEmail(user.getEmail(), user.getDisplayName());
        return AuthenticateResponse
                .builder()
                .accessToken(generatedAccessToken.getToken())
                .refreshToken(generateRefreshToken.getToken())
                .roles(user.getRoles())
                .build();
    }

    @Override
    public RegisterUserResponse registerUser(RegisterUserRequest request) {
        boolean emailExist = userRepository.existsByEmail(request.getEmail());
        if (emailExist) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        User user = User
                .builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .displayName(request.getDisplayName())
                .createdAt(Instant.now())
                .userStatus(UserStatus.PENDING)
                .build();

        //Add Default "USER" Role
        Role role = roleRepository
                .findByName(RoleName.USER)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        UserHasRole userHasRoles = UserHasRole
                .builder()
                .user(user)
                .role(role)
                .build();
        user
                .getUserHasRoles()
                .add(userHasRoles);

        userRepository.save(user);

        emailService.sendRegistrationEmail(user.getEmail());

        return RegisterUserResponse
                .builder()
                .id(user.getId())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .createdAt(user.getCreatedAt())
                .role(user
                        .getUserHasRoles()
                        .stream()
                        .map(userHasRole -> userHasRole
                                .getRole()
                                .getName()
                                .name())
                        .collect(Collectors.toSet()))
                .build();
    }

    @Override
    public RefreshTokenResponse refreshToken(String refreshToken) throws ParseException, JOSEException {
        JWTClaimsSet claimSet = jwtService.validateRefreshToken(refreshToken);

        //Check revoked
        String jwtId = SignedJWT
                .parse(refreshToken)
                .getJWTClaimsSet()
                .getJWTID();
        RedisToken redisToken = redisRepository.findByJwtId(jwtId);
        if (redisToken == null || redisToken.isRevoked()) { //TTL expired or token revoked
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        //generate new accessToken
        //? Banned user can also get Token
        Long userId = Long.valueOf(claimSet.getSubject());
        GeneratedToken generateAccessToken = jwtService.generateAccessToken(userId,
                userRepository.findRolesByUserId(userId));

        return RefreshTokenResponse
                .builder()
                .accessToken(generateAccessToken.getToken())
                .build();
    }

    @Override
    public void performLogout(String refreshToken) throws ParseException, JOSEException {
        JWTClaimsSet claimSet = jwtService.validateRefreshToken(refreshToken);
        String jwtId = claimSet.getJWTID();
        RedisToken redisToken = redisRepository.findByJwtId(jwtId);

        if (redisToken == null) { //TTL expired or old refresh_token
            return;
        }

        redisToken.setRevoked(true);
        redisRepository.save(redisToken);
    }

    @Override
    public void verifyEmailToken(String token) {
        VerificationEmail verificationEmail =
                verificationEmailRepository
                        .findByToken(token)
                        .orElseThrow(() ->
                                new AppException(ErrorCode.VALIDATION_FAILED));
        if (verificationEmail
                .getExpiryDate()
                .isBefore(Instant.now())) {
            throw new AppException(ErrorCode.VALIDATION_FAILED);
        }

        User user = verificationEmail.getUser();
        if (user
                .getUserStatus()
                .equals(UserStatus.PENDING)) {
            user.setUserStatus(UserStatus.ACTIVE);
            userRepository.save(user);
        }
    }
}
