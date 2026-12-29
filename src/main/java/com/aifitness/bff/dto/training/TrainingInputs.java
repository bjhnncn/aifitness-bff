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
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Validated GraphQL inputs, forwarded as-is to {@code aifitness-service}. */
public final class TrainingInputs {

    private TrainingInputs() {
    }

    /** Parses an ISO date, or returns null when it is not a valid date. */
    public static LocalDate parseDate(String value) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public record ProfileInput(
            @NotNull @DecimalMin("100") @DecimalMax("250") Double heightCm,
            @NotNull @DecimalMin("25") @DecimalMax("300") Double weightKg,
            @NotNull @Min(14) @Max(100) Integer age,
            @NotNull Sex sex,
            @NotNull ActivityLevel activity,
            @NotNull Goal goal,
            @NotNull @Min(1) @Max(14) Integer weeklyWorkoutGoal,
            @NotNull DietPreference dietPreference,
            @NotNull ExperienceLevel experienceLevel,
            @NotNull TrainingPlace trainingPlace,
            @NotNull @Min(20) @Max(120) Integer sessionMinutes,
            @NotNull List<@NotNull InjuryArea> avoidAreas) {

        @JsonIgnore
        @AssertTrue(message = "avoidAreas must not contain duplicates")
        public boolean isAvoidAreasUnique() {
            return avoidAreas == null || avoidAreas.stream().distinct().count() == avoidAreas.size();
        }
    }

    public record WorkoutSetInput(Integer reps, Double weightKg, Integer durationSeconds, Double distanceMeters) {
    }

    public record WorkoutEntryInput(
            @NotBlank @Size(max = 80, message = "exerciseName must be at most 80 characters") String exerciseName,
            @Size(max = 64) String exerciseId,
            @NotNull MuscleGroup muscleGroup,
            @NotNull ExerciseKind kind,
            @NotNull @Size(min = 1, max = 50, message = "an entry needs 1-50 sets") List<WorkoutSetInput> sets) {

        @JsonIgnore
        @AssertTrue(message = "sets do not match the exercise kind or are out of range")
        public boolean isSetsValid() {
            if (kind == null || sets == null) {
                return true; // reported by the other constraints
            }
            for (WorkoutSetInput s : sets) {
                if (s == null || !setValid(s)) {
                    return false;
                }
            }
            return true;
        }

        private boolean setValid(WorkoutSetInput s) {
            switch (kind) {
                case STRENGTH:
                    double w = s.weightKg() == null ? 0 : s.weightKg();
                    return s.reps() != null && s.reps() >= 1 && s.reps() <= 500 && w >= 0 && w <= 1000;
                case CARDIO:
                    boolean hasDuration = s.durationSeconds() != null;
                    boolean hasDistance = s.distanceMeters() != null;
                    if (!hasDuration && !hasDistance) {
                        return false;
                    }
                    if (hasDuration && (s.durationSeconds() <= 0 || s.durationSeconds() > 86400)) {
                        return false;
                    }
                    return !hasDistance || (s.distanceMeters() > 0 && s.distanceMeters() <= 1_000_000);
                case TIMED:
                    return s.durationSeconds() != null && s.durationSeconds() >= 1 && s.durationSeconds() <= 86400;
                default:
                    return false;
            }
        }
    }

    public record WorkoutInput(
            @NotNull String date,
            @Size(max = 80, message = "title must be at most 80 characters") String title,
            @Min(1) @Max(1440) Integer durationMinutes,
            @Min(1) @Max(10) Integer rpe,
            @Size(max = 500, message = "notes must be at most 500 characters") String notes,
            @NotNull @Size(min = 1, max = 30, message = "a workout needs 1-30 entries")
            List<@Valid @NotNull WorkoutEntryInput> entries) {

        @JsonIgnore
        @AssertTrue(message = "date must be a valid ISO date, at most 1 day in the future")
        public boolean isDateValid() {
            if (date == null) {
                return true; // reported by @NotNull
            }
            LocalDate parsed = parseDate(date);
            return parsed != null && !parsed.isAfter(LocalDate.now().plusDays(1));
        }
    }

    public record WeightInput(
            @NotNull String date,
            @NotNull @DecimalMin("25") @DecimalMax("300") Double weightKg) {

        @JsonIgnore
        @AssertTrue(message = "date must be a valid ISO date")
        public boolean isDateValid() {
            return date == null || parseDate(date) != null;
        }
    }

    public record RoutineInput(
            @NotBlank @Size(max = 60, message = "name must be at most 60 characters") String name,
            @NotNull @Size(min = 1, max = 30, message = "a routine needs 1-30 entries")
            List<@Valid @NotNull WorkoutEntryInput> entries) {
    }
}
