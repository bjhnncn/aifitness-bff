package com.aifitness.bff.client;

import com.aifitness.bff.dto.common.MessageResponse;
import com.aifitness.bff.dto.contact.ContactRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Calls the contact endpoint of {@code aifitness-service}. */
@Component
public class ContactClient {

    private final RestClient serviceRestClient;

    public ContactClient(RestClient serviceRestClient) {
        this.serviceRestClient = serviceRestClient;
    }

    public MessageResponse send(ContactRequest request) {
        return serviceRestClient.post()
                .uri("/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(MessageResponse.class);
    }
}

