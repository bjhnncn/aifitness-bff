package com.aifitness.bff.controller;

import com.aifitness.bff.client.ExerciseDbClient;
import com.aifitness.bff.client.UpstreamException;
import com.aifitness.bff.dto.exercise.Exercise;
import com.aifitness.bff.exception.GraphQlExceptionResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.GraphQlTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.test.tester.GraphQlTester;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@GraphQlTest(ExerciseGraphQlController.class)
@Import(GraphQlExceptionResolver.class)
class ExerciseByNameGraphQlTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockBean
    private ExerciseDbClient exerciseDbClient;

    @Test
    void returnsExerciseAndLazyGifDataUrl() {
        when(exerciseDbClient.exerciseByName("push-up"))
                .thenReturn(new Exercise("0001", "push-up", null, "chest"));
        when(exerciseDbClient.image("0001")).thenReturn(new byte[]{1, 2, 3});

        graphQlTester.document("{ exerciseByName(name:\"push-up\") { id name gifDataUrl } }")
                .execute()
                .path("exerciseByName.id").entity(String.class).isEqualTo("0001")
                .path("exerciseByName.gifDataUrl").entity(String.class).isEqualTo("data:image/gif;base64,AQID");
    }

    @Test
    void noMatchReturnsNull() {
        when(exerciseDbClient.exerciseByName("zzzz")).thenReturn(null);

        graphQlTester.document("{ exerciseByName(name:\"zzzz\") { id } }")
                .execute()
                .errors().verify()
                .path("exerciseByName").valueIsNull();
    }

    @Test
    void rateLimitMapsToUpstreamRateLimitedCode() {
        when(exerciseDbClient.exerciseByName("squat"))
                .thenThrow(new UpstreamException("UPSTREAM_RATE_LIMITED", "limit"));

        graphQlTester.document("{ exerciseByName(name:\"squat\") { id } }")
                .execute()
                .errors().expect(e -> "UPSTREAM_RATE_LIMITED".equals(e.getExtensions().get("code"))).verify();
    }

    @Test
    void blankOrTooLongNameIsBadUserInput() {
        String tooLong = "a".repeat(61);
        for (String name : new String[]{"   ", tooLong}) {
            graphQlTester.document("{ exerciseByName(name:\"" + name + "\") { id } }")
                    .execute()
                    .errors().expect(e -> "BAD_USER_INPUT".equals(e.getExtensions().get("code"))).verify();
        }
        verifyNoInteractions(exerciseDbClient);
    }
}

