package com.aifitness.bff.exception;

import com.aifitness.bff.client.UpstreamException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

/**
 * Maps exceptions to GraphQL errors with a stable {@code extensions.code}.
 * Messages are generic so upstream details and secrets never leak.
 */
@Component
public class GraphQlExceptionResolver extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        String code;
        String message;
        ErrorType type;

        if (ex instanceof RestClientResponseException upstream) {
            int status = upstream.getStatusCode().value();
            if (status == 401) {
                code = "UNAUTHENTICATED";
                message = "Authentication failed";
                type = ErrorType.UNAUTHORIZED;
            } else if (status == 409) {
                code = "CONFLICT";
                message = "Resource already exists";
                type = ErrorType.BAD_REQUEST;
            } else if (status == 404) {
                code = "NOT_FOUND";
                message = "Resource not found";
                type = ErrorType.NOT_FOUND;
            } else if (status == 400 || status == 422) {
                code = "BAD_USER_INPUT";
                message = "Invalid input";
                type = ErrorType.BAD_REQUEST;
            } else {
                return internal(env);
            }
        } else if (ex instanceof UnauthenticatedException) {
            code = "UNAUTHENTICATED";
            message = "Authentication required";
            type = ErrorType.UNAUTHORIZED;
        } else if (ex instanceof BadUserInputException) {
            code = "BAD_USER_INPUT";
            message = ex.getMessage();
            type = ErrorType.BAD_REQUEST;
        } else if (ex instanceof ConstraintViolationException || ex instanceof BindException) {
            code = "BAD_USER_INPUT";
            message = "Validation failed: " + validationDetail(ex);
            type = ErrorType.BAD_REQUEST;
        } else if (ex instanceof UpstreamException upstream) {
            code = upstream.getCode();
            message = upstream.getMessage();
            type = ErrorType.INTERNAL_ERROR;
        } else {
            return internal(env);
        }
        return build(env, type, code, message);
    }

    private static String validationDetail(Throwable ex) {
        if (ex instanceof ConstraintViolationException cve) {
            return cve.getConstraintViolations().stream()
                    .map(v -> v.getMessage())
                    .sorted()
                    .reduce((a, b) -> a + "; " + b)
                    .orElse("invalid input");
        }
        BindException be = (BindException) ex;
        return be.getAllErrors().stream()
                .map(e -> e.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("invalid input");
    }

    private static GraphQLError internal(DataFetchingEnvironment env) {
        return build(env, ErrorType.INTERNAL_ERROR, "INTERNAL", "Internal error");
    }

    private static GraphQLError build(DataFetchingEnvironment env, ErrorType type, String code, String message) {
        return GraphqlErrorBuilder.newError(env)
                .errorType(type)
                .message(message)
                .extensions(Map.of("code", code))
                .build();
    }
}
