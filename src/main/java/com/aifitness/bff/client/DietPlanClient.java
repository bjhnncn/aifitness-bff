package com.aifitness.bff.client;

import com.aifitness.bff.dto.dietplan.DietPlanResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

/** Calls the diet-plan endpoints of {@code aifitness-service}. */
@Component
public class DietPlanClient {

    private final RestClient serviceRestClient;

    public DietPlanClient(RestClient serviceRestClient) {
        this.serviceRestClient = serviceRestClient;
    }

    public List<DietPlanResponse> list() {
        DietPlanResponse[] plans = serviceRestClient.get()
                .uri("/diet-plans")
                .retrieve()
                .body(DietPlanResponse[].class);
        return plans == null ? List.of() : Arrays.asList(plans);
    }

    public DietPlanResponse get(String planCode) {
        return serviceRestClient.get()
                .uri("/diet-plans/{planCode}", planCode)
                .retrieve()
                .body(DietPlanResponse.class);
    }
}

