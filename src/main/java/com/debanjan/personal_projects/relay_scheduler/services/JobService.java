package com.debanjan.personal_projects.relay_scheduler.services;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class JobService {

    private final RestClient restClient;

    public JobService(RestClient restClient) {
        this.restClient = restClient;
    }

    public String fetchEndpoint(String endpoint) {
        return restClient.get()
                .uri(endpoint)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }
}
