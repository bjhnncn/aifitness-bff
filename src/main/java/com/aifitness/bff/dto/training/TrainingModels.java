package com.aifitness.bff.dto.training;

import com.aifitness.bff.dto.training.TrainingEnums.ActivityLevel;
import com.aifitness.bff.dto.training.TrainingEnums.DietPreference;
import com.aifitness.bff.dto.training.TrainingEnums.ExperienceLevel;
import com.aifitness.bff.dto.training.TrainingEnums.InjuryArea;
import com.aifitness.bff.dto.training.TrainingEnums.TrainingPlace;
import com.aifitness.bff.dto.training.TrainingEnums.ExerciseKind;
import com.aifitness.bff.dto.training.TrainingEnums.Goal;
import com.aifitness.bff.dto.training.TrainingEnums.MuscleGroup;
import com.aifitness.bff.dto.training.TrainingEnums.Sex;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Response shapes returned by {@code aifitness-service} and exposed through GraphQL. */
public final class TrainingModels {

    private TrainingModels() {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Profile(Double heightCm, Double weightKg, Integer age, Sex sex,
                          ActivityLevel activity, Goal goal, Integer weeklyWorkoutGoal,
                          DietPreference dietPreference, ExperienceLevel experienceLevel,
                          TrainingPlace trainingPlace, Integer sessionMinutes, List<InjuryArea> avoidAreas) {

        /** Missing values from the service get defaults: VEG, BEGINNER, GYM, 45 minutes, no areas. */
        public Profile {
            if (dietPreference == null) {
                dietPreference = DietPreference.VEG;
            }
            if (experienceLevel == null) {
                experienceLevel = ExperienceLevel.BEGINNER;
            }
            if (trainingPlace == null) {
                trainingPlace = TrainingPlace.GYM;
            }
            if (sessionMinutes == null) {
                sessionMinutes = 45;
            }
            avoidAreas = avoidAreas == null ? List.of() : List.copyOf(avoidAreas);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WorkoutSet(Integer reps, Double weightKg, Integer durationSeconds, Double distanceMeters) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WorkoutEntry(String exerciseName, String exerciseId, MuscleGroup muscleGroup,
                               ExerciseKind kind, List<WorkoutSet> sets) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Workout(String id, String date, String title, Integer durationMinutes, Integer rpe,
                          String notes, List<WorkoutEntry> entries) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WeightEntry(String date, Double weightKg) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Routine(String id, String name, List<WorkoutEntry> entries) {
    }
}
