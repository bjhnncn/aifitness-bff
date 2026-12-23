package com.aifitness.bff.service;

import com.aifitness.bff.dto.exercise.PlanTier;

import java.util.List;
import java.util.Set;

/** Pure tier-based filtering of ExerciseDB body parts. */
public final class BodyPartFilter {

    private static final Set<String> GOLD_EXCLUDED = Set.of("waist", "neck", "cardio");
    private static final Set<String> SILVER_ALLOWED =
            Set.of("chest", "back", "legs", "lower legs", "upper legs");

    private BodyPartFilter() {
    }

    public static List<String> filter(PlanTier tier, List<String> all) {
        switch (tier) {
            case GOLD:
                return all.stream().filter(p -> !GOLD_EXCLUDED.contains(p)).toList();
            case SILVER:
                return all.stream().filter(SILVER_ALLOWED::contains).toList();
            case DIAMOND:
            default:
                return all;
        }
    }
}

