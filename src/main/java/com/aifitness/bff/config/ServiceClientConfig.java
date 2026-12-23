package com.aifitness.bff.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Configures the {@link RestClient} used to call {@code aifitness-service}'s
 * {@code /internal/**} endpoints. The request factory disables request body
 * buffering so that the MJPEG video stream proxy forwards bytes as they
 * arrive instead of waiting for the whole (effectively infinite) response.
 */
@Configuration
public class ServiceClientConfig {

    @Bean
    public RestClient serviceRestClient(@Value("${service.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setBufferRequestBody(false);
        // No read timeout: the video feed is a long-lived streaming connection.
        requestFactory.setConnectTimeout(5_000);

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}

