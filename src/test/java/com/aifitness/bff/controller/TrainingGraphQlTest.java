package com.aifitness.bff.controller;

import com.aifitness.bff.client.TrainingClient;
import com.aifitness.bff.dto.training.TrainingEnums.ActivityLevel;
import com.aifitness.bff.dto.training.TrainingEnums.DietPreference;
import com.aifitness.bff.dto.training.TrainingEnums.ExperienceLevel;
import com.aifitness.bff.dto.training.TrainingEnums.InjuryArea;
import com.aifitness.bff.dto.training.TrainingEnums.TrainingPlace;
import com.aifitness.bff.dto.training.TrainingEnums.Goal;
import com.aifitness.bff.dto.training.TrainingEnums.Sex;
import com.aifitness.bff.dto.training.TrainingInputs.ProfileInput;
import com.aifitness.bff.dto.training.TrainingModels.Profile;
import com.aifitness.bff.dto.training.TrainingEnums.ExerciseKind;
import com.aifitness.bff.dto.training.TrainingEnums.MuscleGroup;
import com.aifitness.bff.dto.training.TrainingInputs.WorkoutInput;
import com.aifitness.bff.dto.training.TrainingModels.Workout;
import com.aifitness.bff.dto.training.TrainingModels.WorkoutEntry;
import com.aifitness.bff.dto.training.TrainingModels.WorkoutSet;
import com.aifitness.bff.config.AuthContext;
import com.aifitness.bff.exception.GraphQlExceptionResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.test.autoconfigure.graphql.GraphQlTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.ExecutionGraphQlService;
import org.springframework.graphql.test.tester.ExecutionGraphQlServiceTester;
import org.springframework.graphql.test.tester.GraphQlTester;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@GraphQlTest({ProfileGraphQlController.class, WorkoutGraphQlController.class,
        BodyWeightGraphQlController.class, RoutineGraphQlController.class})
@Import({GraphQlExceptionResolver.class, ValidationAutoConfiguration.class})
class TrainingGraphQlTest {

    private static final String TOKEN = "Bearer test-token";

    @Autowired
    private GraphQlTester anonymous;

    @Autowired
    private ExecutionGraphQlService service;

    @MockBean
    private TrainingClient trainingClient;

    /** Tester that behaves as if the interceptor had put the Authorization header into the context. */
    private GraphQlTester authed() {
        ExecutionGraphQlService withAuth = request -> {
            request.configureExecutionInput((input, builder) ->
                    builder.graphQLContext(Map.<Object, Object>of(AuthContext.KEY, TOKEN)).build());
            return service.execute(request);
        };
        return ExecutionGraphQlServiceTester.create(withAuth);
    }

    private static void expectCode(GraphQlTester.Response response, String code) {
        response.errors().expect(e -> code.equals(e.getExtensions().get("code"))).verify();
    }

    @Test
    void everyNewOperationWithoutTokenIsUnauthenticated() {
        List<String> documents = List.of(
                "{ myProfile { age } }",
                "{ workouts(from:\"2026-12-01\", to:\"2026-12-31\") { id } }",
                "{ bodyWeights(from:\"2026-12-01\", to:\"2026-12-31\") { date } }",
                "{ myRoutines { id } }",
                "mutation { saveProfile(input:{heightCm:180, weightKg:80, age:30, sex:MALE, activity:LIGHT,"
                        + " goal:MAINTAIN, weeklyWorkoutGoal:3, dietPreference:VEG, experienceLevel:BEGINNER, trainingPlace:GYM, sessionMinutes:45, avoidAreas:[]}) { age } }",
                "mutation { logWorkout(input:{date:\"2026-12-29\", entries:[{exerciseName:\"Bench\","
                        + " muscleGroup:CHEST, kind:STRENGTH, sets:[{reps:10}]}]}) { id } }",
                "mutation { deleteWorkout(id:\"1\") }",
                "mutation { logBodyWeight(input:{date:\"2026-12-29\", weightKg:80}) { date } }",
                "mutation { saveRoutine(input:{name:\"Push\", entries:[{exerciseName:\"Bench\","
                        + " muscleGroup:CHEST, kind:STRENGTH, sets:[{reps:10}]}]}) { id } }",
                "mutation { deleteRoutine(id:\"1\") }");

        for (String document : documents) {
            expectCode(anonymous.document(document).execute(), "UNAUTHENTICATED");
        }
        verifyNoInteractions(trainingClient);
    }

    @Test
    void strengthSetWithoutRepsIsBadUserInput() {
        expectCode(authed().document("""
                mutation { logWorkout(input:{date:"%s", entries:[{exerciseName:"Bench press",
                  muscleGroup:CHEST, kind:STRENGTH, sets:[{weightKg:60}]}]}) { id } }
                """.formatted(LocalDate.now())).execute(), "BAD_USER_INPUT");
        verifyNoInteractions(trainingClient);
    }

    @Test
    void workoutsFromAfterToIsBadUserInput() {
        expectCode(authed().document("{ workouts(from:\"2026-12-31\", to:\"2026-12-01\") { id } }").execute(),
                "BAD_USER_INPUT");
        verifyNoInteractions(trainingClient);
    }

    @Test
    void logWorkoutReturnsSavedWorkoutWithEntriesAndSets() {
        String today = LocalDate.now().toString();
        Workout saved = new Workout("w1", today, null, null, null, null,
                List.of(new WorkoutEntry("Bench press", null, MuscleGroup.CHEST, ExerciseKind.STRENGTH,
                        List.of(new WorkoutSet(10, 60.0, null, null)))));
        when(trainingClient.logWorkout(eq(TOKEN), any(WorkoutInput.class))).thenReturn(saved);

        authed().document("""
                        mutation { logWorkout(input:{date:"%s", entries:[{exerciseName:"Bench press",
                          muscleGroup:CHEST, kind:STRENGTH, sets:[{reps:10, weightKg:60}]}]}) {
                          id date entries { exerciseName sets { reps weightKg } } } }
                        """.formatted(today))
                .execute()
                .path("logWorkout.id").entity(String.class).isEqualTo("w1")
                .path("logWorkout.entries[0].exerciseName").entity(String.class).isEqualTo("Bench press")
                .path("logWorkout.entries[0].sets[0].reps").entity(Integer.class).isEqualTo(10)
                .path("logWorkout.entries[0].sets[0].weightKg").entity(Double.class).isEqualTo(60.0);
        verify(trainingClient).logWorkout(eq(TOKEN), any(WorkoutInput.class));
    }

    @Test
    void saveProfileReturnsNonVegPreference() {
        when(trainingClient.saveProfile(eq(TOKEN), any(ProfileInput.class)))
                .thenAnswer(inv -> {
                    ProfileInput in = inv.getArgument(1);
                    return new Profile(in.heightCm(), in.weightKg(), in.age(), in.sex(), in.activity(),
                            in.goal(), in.weeklyWorkoutGoal(), in.dietPreference(), in.experienceLevel(),
                            in.trainingPlace(), in.sessionMinutes(), in.avoidAreas());
                });

        authed().document("""
                        mutation { saveProfile(input:{heightCm:180, weightKg:80, age:30, sex:MALE, activity:LIGHT,
                          goal:MAINTAIN, weeklyWorkoutGoal:3, dietPreference:NONVEG, experienceLevel:BEGINNER, trainingPlace:GYM, sessionMinutes:45, avoidAreas:[]}) { dietPreference } }
                        """)
                .execute()
                .path("saveProfile.dietPreference").entity(String.class).isEqualTo("NONVEG");
    }

    @Test
    void myProfileReturnsStoredDietPreference() {
        when(trainingClient.getProfile(TOKEN)).thenReturn(new Profile(180.0, 80.0, 30, Sex.MALE,
                ActivityLevel.LIGHT, Goal.MAINTAIN, 3, DietPreference.EGG, ExperienceLevel.ADVANCED, TrainingPlace.HOME, 60, List.of(InjuryArea.KNEE)));

        authed().document("{ myProfile { dietPreference } }").execute()
                .path("myProfile.dietPreference").entity(String.class).isEqualTo("EGG");
    }

    @Test
    void missingDietPreferenceFromServiceDefaultsToVeg() {
        when(trainingClient.getProfile(TOKEN)).thenReturn(new Profile(180.0, 80.0, 30, Sex.MALE,
                ActivityLevel.LIGHT, Goal.MAINTAIN, 3, null, null, null, null, null));

        authed().document("{ myProfile { dietPreference } }").execute()
                .path("myProfile.dietPreference").entity(String.class).isEqualTo("VEG");
    }

    @Test
    void invalidDietPreferenceIsRejectedByGraphQl() {
        authed().document("""
                        mutation { saveProfile(input:{heightCm:180, weightKg:80, age:30, sex:MALE, activity:LIGHT,
                          goal:MAINTAIN, weeklyWorkoutGoal:3, dietPreference:KETO, experienceLevel:BEGINNER, trainingPlace:GYM, sessionMinutes:45, avoidAreas:[]}) { dietPreference } }
                        """)
                .execute()
                .errors().expect(e -> true).verify();
        verifyNoInteractions(trainingClient);
    }

    private static String profileMutation(String minutes, String areas) {
        return "mutation { saveProfile(input:{heightCm:180, weightKg:80, age:30, sex:MALE, activity:LIGHT,"
                + " goal:MAINTAIN, weeklyWorkoutGoal:3, dietPreference:VEG, experienceLevel:ADVANCED,"
                + " trainingPlace:HOME, sessionMinutes:" + minutes + ", avoidAreas:" + areas + "}) {"
                + " experienceLevel trainingPlace sessionMinutes avoidAreas } }";
    }
    @Test
    void saveProfileRoundTripsNewFields() {
        when(trainingClient.saveProfile(eq(TOKEN), any(ProfileInput.class)))
                .thenAnswer(inv -> {
                    ProfileInput in = inv.getArgument(1);
                    return new Profile(in.heightCm(), in.weightKg(), in.age(), in.sex(), in.activity(),
                            in.goal(), in.weeklyWorkoutGoal(), in.dietPreference(), in.experienceLevel(),
                            in.trainingPlace(), in.sessionMinutes(), in.avoidAreas());
                });
        authed().document(profileMutation("90", "[KNEE, LOWER_BACK]")).execute()
                .path("saveProfile.experienceLevel").entity(String.class).isEqualTo("ADVANCED")
                .path("saveProfile.trainingPlace").entity(String.class).isEqualTo("HOME")
                .path("saveProfile.sessionMinutes").entity(Integer.class).isEqualTo(90)
                .path("saveProfile.avoidAreas").entityList(String.class).containsExactly("KNEE", "LOWER_BACK");
    }
    @Test
    void sessionMinutesBelowTwentyIsBadUserInput() {
        expectCode(authed().document(profileMutation("10", "[]")).execute(), "BAD_USER_INPUT");
        verifyNoInteractions(trainingClient);
    }
    @Test
    void duplicateAvoidAreaIsBadUserInput() {
        expectCode(authed().document(profileMutation("45", "[KNEE, KNEE]")).execute(), "BAD_USER_INPUT");
        verifyNoInteractions(trainingClient);
    }
    @Test
    void missingNewFieldsFromServiceGetDefaults() {
        when(trainingClient.getProfile(TOKEN)).thenReturn(new Profile(180.0, 80.0, 30, Sex.MALE,
                ActivityLevel.LIGHT, Goal.MAINTAIN, 3, null, null, null, null, null));
        authed().document("{ myProfile { experienceLevel trainingPlace sessionMinutes avoidAreas } }").execute()
                .path("myProfile.experienceLevel").entity(String.class).isEqualTo("BEGINNER")
                .path("myProfile.trainingPlace").entity(String.class).isEqualTo("GYM")
                .path("myProfile.sessionMinutes").entity(Integer.class).isEqualTo(45)
                .path("myProfile.avoidAreas").entityList(String.class).hasSize(0);
    }    @Test
    void myProfileReturnsNullWhenServiceHasNone() {
        when(trainingClient.getProfile(TOKEN)).thenReturn(null);

        authed().document("{ myProfile { age } }").execute().path("myProfile").valueIsNull();
    }
}
