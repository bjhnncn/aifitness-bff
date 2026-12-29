package com.aifitness.bff.client;

import com.aifitness.bff.config.CacheConfig;
import com.aifitness.bff.dto.exercise.Exercise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SpringJUnitConfig(ExerciseByNameClientTest.Cfg.class)
class ExerciseByNameClientTest {

    private static final String BASE = "http://exercisedb.test";

    @Configuration
    @Import(CacheConfig.class)
    static class Cfg {
        @Bean
        RestClient.Builder restClientBuilder() {
            return RestClient.builder();
        }

        @Bean
        MockRestServiceServer mockServer(RestClient.Builder builder) {
            return MockRestServiceServer.bindTo(builder).build();
        }

        @Bean
        ExerciseDbClient exerciseDbClient(RestClient.Builder builder, MockRestServiceServer ignored) {
            return new ExerciseDbClient(builder, BASE, "test-key");
        }
    }

    @Autowired
    private ExerciseDbClient client;

    @Autowired
    private MockRestServiceServer server;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void reset() {
        server.reset();
        cacheManager.getCacheNames().forEach(n -> cacheManager.getCache(n).clear());
    }

    private void expectLookup(String name, String body) {
        server.expect(requestTo(BASE + "/exercises/name/" + name + "?limit=10&offset=0"))
                .andExpect(header("X-RapidAPI-Key", "test-key"))
                .andExpect(header("X-RapidAPI-Host", "exercisedb.p.rapidapi.com"))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }

    @Test
    void exactMatchBeatsPartialMatch() {
        expectLookup("push-up", """
                [{"id":"1","name":"close-grip push-up","bodyPart":"chest"},
                 {"id":"2","name":"Push-Up","bodyPart":"chest"},
                 {"id":"3","name":"push-up to side plank","bodyPart":"chest"}]""");

        Exercise result = client.exerciseByName("push-up");

        assertEquals("2", result.id());
        server.verify();
    }

    @Test
    void shortestPartialMatchWinsWhenNoExactMatch() {
        expectLookup("push", """
                [{"id":"1","name":"push-up to side plank","bodyPart":"chest"},
                 {"id":"2","name":"push-up","bodyPart":"chest"}]""");

        assertEquals("2", client.exerciseByName("push").id());
    }

    @Test
    void emptyUpstreamListGivesNull() {
        expectLookup("zzzz", "[]");

        assertNull(client.exerciseByName("zzzz"));
    }

    @Test
    void secondCallWithSameNameDoesNotCallUpstream() {
        expectLookup("squat", """
                [{"id":"9","name":"squat","bodyPart":"upper legs"}]""");

        Exercise first = client.exerciseByName("squat");
        Exercise second = client.exerciseByName("SQUAT");

        assertEquals("9", first.id());
        assertEquals("9", second.id());
        server.verify(); // exactly one upstream request was expected and made
    }

    @Test
    void noMatchResultIsCachedToo() {
        expectLookup("nothing", "[]");

        assertNull(client.exerciseByName("nothing"));
        assertNull(client.exerciseByName("Nothing"));
        server.verify();
    }

    @Test
    void rateLimitMapsToUpstreamRateLimitedAndIsNotCached() {
        server.expect(requestTo(BASE + "/exercises/name/curl?limit=10&offset=0"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        UpstreamException ex = assertThrows(UpstreamException.class, () -> client.exerciseByName("curl"));
        assertEquals("UPSTREAM_RATE_LIMITED", ex.getCode());

        // the failure was not cached: the next call goes upstream again
        server.reset();
        expectLookup("curl", """
                [{"id":"5","name":"curl","bodyPart":"upper arms"}]""");
        assertEquals("5", client.exerciseByName("curl").id());
    }

    @Test
    void unauthorizedMapsToUpstreamUnauthorized() {
        server.expect(requestTo(BASE + "/exercises/name/lunge?limit=10&offset=0"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        UpstreamException ex = assertThrows(UpstreamException.class, () -> client.exerciseByName("lunge"));
        assertEquals("UPSTREAM_UNAUTHORIZED", ex.getCode());
    }
}

