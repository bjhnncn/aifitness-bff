package com.aifitness.bff.exception;

/** Thrown when a protected operation is called without a usable Authorization header. */
public class UnauthenticatedException extends RuntimeException {

    public UnauthenticatedException() {
        super("Authentication required");
    }
}

