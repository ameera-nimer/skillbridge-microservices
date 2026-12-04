package com.skillbridge.application.client;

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

    public Map<?, ?> getUser(Long id) {
        try {
            Map<?, ?> u = rest.getForObject("http://user-service/api/users/{id}", Map.class, id);
            if (u == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User " + id + " not found");
            return u;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User " + id + " not found");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "user-service unavailable");
        }
    }

    public Map<?, ?> requireRole(Long id, String role) {
        Map<?, ?> u = getUser(id);
        if (!role.equals(u.get("role"))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User " + id + " is not " + role);
        return u;
    }
}
