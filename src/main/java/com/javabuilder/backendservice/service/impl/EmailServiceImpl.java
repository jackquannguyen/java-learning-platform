package com.javabuilder.backendservice.service.impl;

import com.javabuilder.backendservice.service.EmailService;
import com.javabuilder.backendservice.service.VerificationEmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
@Async("mailTaskExecutor")
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final VerificationEmailService verificationEmailService;

    @Value("${spring.mail.username}")
    private String sender;

    public void sendEmail(String receiveEmail, String subject, String template,
                          Context context) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            String content = templateEngine.process(template, context);
            helper.setFrom(sender);
            helper.setTo(receiveEmail);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(mimeMessage);
        } catch (RuntimeException | MessagingException ex) {
            log.error("Send mail to {} failed", receiveEmail, ex);
        }
    }

    @Override
    public void sendRegistrationEmail(String receiveEmail) {

        String verificationUrl = verificationEmailService.createVerificationToken(receiveEmail);

        Context context = new Context();
        context.setVariable("verificationUrl", verificationUrl);
        sendEmail(receiveEmail, "Registration confirmation", "thymeleaf/register.html", context);
    }

    @Override
    public void sendLoginEmail(String receiveEmail, String username) {
        Context context = new Context();
        context.setVariable("username", username);
        context.setVariable("loginTime", LocalDateTime
                .now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        sendEmail(receiveEmail, "Login success", "thymeleaf/login.html", context);
    }
}
