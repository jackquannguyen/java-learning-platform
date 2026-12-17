package com.javabuilder.backendservice.service;

public interface EmailService {
    void sendRegistrationEmail(String email, String username);

    void sendLoginEmail(String email, String username);
}
