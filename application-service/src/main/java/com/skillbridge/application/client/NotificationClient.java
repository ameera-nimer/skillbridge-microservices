package com.skillbridge.application.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Component
public class NotificationClient {
    private final RestTemplate rest;
    public NotificationClient(RestTemplate rest) { this.rest = rest; }

    /** Fire-and-forget call to notification-service; failures never break the main flow. */
    public void notify(Long userId, String email, String subject, String message) {
        try {
            rest.postForObject("http://notification-service/api/notifications",
                Map.of("userId", userId, "email", email == null ? "" : email, "subject", subject, "message", message), Map.class);
        } catch (RestClientException ignored) { }
    }
}
