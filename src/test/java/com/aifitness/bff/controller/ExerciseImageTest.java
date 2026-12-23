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
import java.util.List;
import static org.mockito.Mockito.when;
@GraphQlTest(ExerciseGraphQlController.class)
@Import(GraphQlExceptionResolver.class)
class ExerciseImageTest {
    @Autowired
    private GraphQlTester graphQlTester;
    @MockBean
    private ExerciseDbClient exerciseDbClient;
    @Test
    void missingGifUrlDoesNotFailTheList() {
        when(exerciseDbClient.exercisesByBodyPart("chest"))
                .thenReturn(List.of(new Exercise("0001", "barbell bench press", null, "chest")));
        graphQlTester.document("{ exercises(bodyPart:\"chest\"){ id name gifUrl } }")
                .execute()
                .errors().verify()
                .path("exercises[0].name").entity(String.class).isEqualTo("barbell bench press")
                .path("exercises[0].gifUrl").valueIsNull();
    }
    @Test
    void gifDataUrlIsBase64DataUrl() {
        when(exerciseDbClient.exercisesByBodyPart("chest"))
                .thenReturn(List.of(new Exercise("0001", "bench", null, "chest")));
        when(exerciseDbClient.image("0001")).thenReturn(new byte[]{1, 2, 3});
        graphQlTester.document("{ exercises(bodyPart:\"chest\"){ gifDataUrl } }")
                .execute()
                .path("exercises[0].gifDataUrl").entity(String.class)
                .isEqualTo("data:image/gif;base64,AQID");
    }
    @Test
    void failedImageGivesNullNotError() {
        when(exerciseDbClient.exercisesByBodyPart("chest"))
                .thenReturn(List.of(new Exercise("0001", "bench", null, "chest")));
        when(exerciseDbClient.image("0001"))
                .thenThrow(new UpstreamException("UPSTREAM_RATE_LIMITED", "limit"));
        graphQlTester.document("{ exercises(bodyPart:\"chest\"){ name gifDataUrl } }")
                .execute()
                .errors().verify()
                .path("exercises[0].name").entity(String.class).isEqualTo("bench")
                .path("exercises[0].gifDataUrl").valueIsNull();
    }
}