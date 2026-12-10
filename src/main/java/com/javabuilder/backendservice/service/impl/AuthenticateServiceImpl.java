package com.javabuilder.backendservice.service.impl;

import com.javabuilder.backendservice.common.RoleName;
import com.javabuilder.backendservice.common.UserStatus;
import com.javabuilder.backendservice.dto.request.AuthenticateRequest;
import com.javabuilder.backendservice.dto.request.RegisterUserRequest;
import com.javabuilder.backendservice.dto.response.AuthenticateResponse;
import com.javabuilder.backendservice.dto.response.RefreshTokenResponse;
import com.javabuilder.backendservice.dto.response.RegisterUserResponse;
import com.javabuilder.backendservice.entity.Role;
import com.javabuilder.backendservice.entity.Token;
import com.javabuilder.backendservice.entity.User;
import com.javabuilder.backendservice.entity.UserHasRole;
import com.javabuilder.backendservice.exception.AppException;
import com.javabuilder.backendservice.exception.ErrorCode;
import com.javabuilder.backendservice.repository.RefreshTokenRepository;
import com.javabuilder.backendservice.repository.RoleRepository;
import com.javabuilder.backendservice.repository.UserRepository;
import com.javabuilder.backendservice.service.AuthenticateService;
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
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class AuthenticateServiceImpl implements AuthenticateService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public AuthenticateResponse authenticate(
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

        return AuthenticateResponse
                .builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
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
                .userStatus(UserStatus.ACTIVE)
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
        Token refToken =
                refreshTokenRepository
                        .findByRefreshToken(refreshToken)
                        .orElseThrow(() -> new AppException(ErrorCode.REFRESH_TOKEN_NOT_FOUND));

        if (refToken.isRevoked()) {
            throw new AppException(ErrorCode.TOKEN_IS_REVOKED);
        }

        JWTClaimsSet claimSet = jwtService.validateRefreshToken(refreshToken);
        Long userId = Long.valueOf(claimSet.getSubject());
        String accessToken = jwtService.generateAccessToken(userId, userRepository.findRolesByUserId(userId));
        return RefreshTokenResponse
                .builder()
                .accessToken(accessToken)
                .build();
    }

    //Check refreshToken cho logout
    @Override
    @Transactional
    public void performLogout(String refreshToken) {
        if (refreshToken != null) {
            Token refToken =
                    refreshTokenRepository
                            .findByRefreshToken(refreshToken)
                            .orElseThrow(() -> new AppException(ErrorCode.REFRESH_TOKEN_NOT_FOUND));

            refToken.setRevoked(true);
        }
    }
}
