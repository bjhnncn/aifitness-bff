package com.aifitness.bff.dto.training;

/** Enums shared by the training GraphQL schema and the service payloads. */
public final class TrainingEnums {

    private TrainingEnums() {
    }

    public enum Sex { MALE, FEMALE }

    public enum ActivityLevel { SEDENTARY, LIGHT, MODERATE, ACTIVE, ATHLETE }

    public enum Goal { LOSE, MAINTAIN, GAIN }

    public enum DietPreference { VEG, EGG, NONVEG }

    public enum ExperienceLevel { BEGINNER, INTERMEDIATE, ADVANCED }

    public enum TrainingPlace { GYM, HOME }

    public enum InjuryArea { SHOULDER, KNEE, LOWER_BACK, WRIST }

    public enum ExerciseKind { STRENGTH, CARDIO, TIMED }

    public enum MuscleGroup { CHEST, BACK, SHOULDERS, ARMS, LEGS, CORE, CARDIO, FULL_BODY }
}


