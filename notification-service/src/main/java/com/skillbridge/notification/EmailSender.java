package com.skillbridge.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Simulated e-mail sender (logs the e-mail). Replace with JavaMailSender + SMTP in production. */
@Component
public class EmailSender {
    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);
    public boolean send(String to, String subject, String body) {
        log.info("EMAIL to={} subject='{}' body='{}'", to, subject, body);
        return true;
    }
}
