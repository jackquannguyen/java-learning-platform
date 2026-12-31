package com.javabuilder.backendservice.service.impl;

import com.javabuilder.backendservice.common.UserStatus;
import com.javabuilder.backendservice.entity.User;
import com.javabuilder.backendservice.entity.VerificationEmail;
import com.javabuilder.backendservice.exception.AppException;
import com.javabuilder.backendservice.exception.ErrorCode;
import com.javabuilder.backendservice.repository.UserRepository;
import com.javabuilder.backendservice.repository.VerificationEmailRepository;
import com.javabuilder.backendservice.service.VerificationEmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationEmailServiceImpl implements VerificationEmailService {

    private final UserRepository userRepository;
    private final VerificationEmailRepository verificationEmailRepository;
    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    public String createVerificationToken(String receiveEmail) {
        User user = userRepository
                .findByEmail(receiveEmail)
                .orElseThrow(() -> new AppException(ErrorCode.EMAIL_NOT_FOUND));

        String token = UUID
                .randomUUID()
                .toString();

        Instant expiryDate = Instant
                .now()
                .plus(Duration.ofHours(24));

        verificationEmailRepository.save(VerificationEmail
                .builder()
                .user(user)
                .token(token)
                .expiryDate(expiryDate)
                .build());

        return baseUrl + "/auth/verify-email?token=" + token;
    }

    @Override
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void cleanUpExpiredVerificationTokens() {
        List<VerificationEmail> expiredTokens = verificationEmailRepository.findAllExpiredToken(Instant.now());
        List<User> unverifiedUsers = expiredTokens
                .stream()
                .map(VerificationEmail::getUser)
                .filter(user -> user.getUserStatus() == UserStatus.PENDING)
                .toList();

        verificationEmailRepository.deleteAll(expiredTokens);
        userRepository.deleteAll(unverifiedUsers);
    }
}
