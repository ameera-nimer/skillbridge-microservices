package com.skillbridge.program.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Component
public class UserClient {
    private final RestTemplate rest;
    public UserClient(RestTemplate rest) { this.rest = rest; }

    /** Calls user-service through Eureka to verify that a user is an ADVISOR. */
    public void requireAdvisor(Long advisorId) {
        try {
            Map<?, ?> u = rest.getForObject("http://user-service/api/users/{id}", Map.class, advisorId);
            if (u == null || !"ADVISOR".equals(u.get("role")))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User " + advisorId + " is not an advisor");
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Advisor " + advisorId + " does not exist");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "user-service unavailable");
        }
    }
}
