package com.aifitness.bff.client;

/** Failure of a third-party upstream call, carrying a GraphQL error code. */
public class UpstreamException extends RuntimeException {

    private final String code;

    public UpstreamException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

