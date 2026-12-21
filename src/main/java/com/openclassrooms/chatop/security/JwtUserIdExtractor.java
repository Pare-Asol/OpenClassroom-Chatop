package com.openclassrooms.chatop.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class JwtUserIdExtractor {
    public Integer extractUserId(Jwt jwt) {
        String subject = jwt.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new IllegalStateException("JWT subject is missing");
        }
        try {
            return Integer.valueOf(subject);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("JWT subject is not a valid integer: " + subject, ex);
        }
    }
}
