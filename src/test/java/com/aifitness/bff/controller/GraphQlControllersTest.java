package com.aifitness.bff.controller;

import com.aifitness.bff.client.AuthClient;
import com.aifitness.bff.client.ExerciseDbClient;
import com.aifitness.bff.dto.auth.LoginRequest;
import com.aifitness.bff.dto.auth.LoginResponse;
import com.aifitness.bff.exception.GraphQlExceptionResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.GraphQlTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@GraphQlTest({AuthGraphQlController.class, ExerciseGraphQlController.class})
@Import(GraphQlExceptionResolver.class)
class GraphQlControllersTest {

    private static final List<String> PARTS =
            List.of("waist", "chest", "cardio", "back", "neck", "upper legs", "biceps");

    @Autowired
    private GraphQlTester graphQlTester;

    @MockBean
    private AuthClient authClient;

    @MockBean
    private ExerciseDbClient exerciseDbClient;

    @Test
    void loginSuccess() {
        when(authClient.login(any(LoginRequest.class))).thenReturn(new LoginResponse("tok-123", "alice"));

        graphQlTester.document("""
                        mutation { login(input:{email:"a@b.com",password:"Passw0rd1"}){ token username } }
                        """)
                .execute()
                .path("login.token").entity(String.class).isEqualTo("tok-123")
                .path("login.username").entity(String.class).isEqualTo("alice");
    }

    @Test
    void loginFailureIsUnauthenticated() {
        when(authClient.login(any(LoginRequest.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.UNAUTHORIZED));

        graphQlTester.document("""
                        mutation { login(input:{email:"a@b.com",password:"bad"}){ token username } }
                        """)
                .execute()
                .errors()
                .expect(e -> "UNAUTHENTICATED".equals(e.getExtensions().get("code")))
                .verify();
    }

    @Test
    void goldExcludesWaistNeckCardio() {
        when(exerciseDbClient.bodyPartList()).thenReturn(PARTS);

        graphQlTester.document("{ bodyParts(plan: GOLD) }")
                .execute()
                .path("bodyParts").entityList(String.class)
                .containsExactly("chest", "back", "upper legs", "biceps");
    }

    @Test
    void silverAllowsOnlyCoreParts() {
        when(exerciseDbClient.bodyPartList()).thenReturn(PARTS);

        graphQlTester.document("{ bodyParts(plan: SILVER) }")
                .execute()
                .path("bodyParts").entityList(String.class)
                .containsExactly("chest", "back", "upper legs");
    }
}

