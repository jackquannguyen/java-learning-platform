package com.javabuilder.backendservice.service;

public interface EmailService {
    void sendRegistrationEmail(String email);

    void sendLoginEmail(String email, String username);
}
