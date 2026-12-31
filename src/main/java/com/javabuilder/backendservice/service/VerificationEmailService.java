package com.javabuilder.backendservice.service;

public interface VerificationEmailService {
    String createVerificationToken(String email);

    void cleanUpExpiredVerificationTokens();
}
