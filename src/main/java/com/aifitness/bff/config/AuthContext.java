package com.aifitness.bff.config;

import com.aifitness.bff.exception.UnauthenticatedException;

/** Helpers for the Authorization header carried in the GraphQL context. */
public final class AuthContext {

    /** GraphQL context key holding the raw {@code Authorization} header value. */
    public static final String KEY = "authorization";

    private AuthContext() {
    }

    /** Returns the header value, or throws {@link UnauthenticatedException} if it is missing. */
    public static String require(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)
                || authorization.substring(7).isBlank()) {
            throw new UnauthenticatedException();
        }
        return authorization;
    }
}

