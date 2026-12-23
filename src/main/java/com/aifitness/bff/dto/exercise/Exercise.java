package com.aifitness.bff.dto.exercise;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Exercise(String id, String name, String gifUrl, String bodyPart) {
}

