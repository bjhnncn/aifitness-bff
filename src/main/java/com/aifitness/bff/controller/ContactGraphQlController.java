package com.aifitness.bff.controller;

import com.aifitness.bff.client.ContactClient;
import com.aifitness.bff.dto.common.MessageResponse;
import com.aifitness.bff.dto.contact.ContactRequest;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class ContactGraphQlController {

    private final ContactClient contactClient;

    public ContactGraphQlController(ContactClient contactClient) {
        this.contactClient = contactClient;
    }

    @MutationMapping
    public MessageResponse sendContactMessage(@Argument @Valid ContactRequest input) {
        return contactClient.send(input);
    }
}

