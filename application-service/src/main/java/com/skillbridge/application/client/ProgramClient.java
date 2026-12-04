package com.skillbridge.application.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Component
public class ProgramClient {
    private final RestTemplate rest;
    public ProgramClient(RestTemplate rest) { this.rest = rest; }

    public Map<?, ?> getProgram(Long id) {
        try {
            Map<?, ?> p = rest.getForObject("http://program-service/api/programs/{id}", Map.class, id);
            if (p == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Program " + id + " not found");
            return p;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Program " + id + " not found");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "program-service unavailable");
        }
    }

    public void assignAdvisor(Long programId, Long advisorId) {
        try { rest.put("http://program-service/api/programs/{id}/advisor/{a}", null, programId, advisorId); }
        catch (RestClientException e) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "program-service unavailable"); }
    }
}
