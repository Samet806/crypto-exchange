package com.cryptoexchange.notification_service.controller;

import com.cryptoexchange.notification_service.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    private final EmailService emailService;

    public TestController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send-verification")
    public ResponseEntity<String> sendVerification(
            @RequestParam String email,
            @RequestParam(required = false) String firstName
    ) {
        String fakeToken = UUID.randomUUID().toString();
        emailService.sendVerificationEmail(email, firstName, fakeToken);
        return ResponseEntity.ok("Verification email sent to " + email + " with token: " + fakeToken);
    }
}