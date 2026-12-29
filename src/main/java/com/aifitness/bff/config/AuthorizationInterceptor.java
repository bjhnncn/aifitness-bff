package com.aifitness.bff.config;

import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;

/** Copies the {@code Authorization} request header into the GraphQL context. The value is never logged. */
@Component
public class AuthorizationInterceptor implements WebGraphQlInterceptor {

    @Override
    public Mono<WebGraphQlResponse> intercept(WebGraphQlRequest request, Chain chain) {
        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header != null && !header.isBlank()) {
            request.configureExecutionInput((input, builder) ->
                    builder.graphQLContext(Map.<Object, Object>of(AuthContext.KEY, header)).build());
        }
        return chain.next(request);
    }
}

