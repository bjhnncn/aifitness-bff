package com.aifitness.bff.controller;

import com.aifitness.bff.client.DietPlanClient;
import com.aifitness.bff.dto.dietplan.DietPlanResponse;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class DietPlanGraphQlController {

    private final DietPlanClient dietPlanClient;

    public DietPlanGraphQlController(DietPlanClient dietPlanClient) {
        this.dietPlanClient = dietPlanClient;
    }

    @QueryMapping
    public DietPlanResponse dietPlan(@Argument String planCode) {
        return dietPlanClient.get(planCode);
    }

    @QueryMapping
    public List<DietPlanResponse> dietPlans() {
        return dietPlanClient.list();
    }
}

