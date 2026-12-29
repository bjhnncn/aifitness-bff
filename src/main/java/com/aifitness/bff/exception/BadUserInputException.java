package com.aifitness.bff.exception;

/** Thrown for input that fails validation outside Bean Validation (for example date ranges). */
public class BadUserInputException extends RuntimeException {

    public BadUserInputException(String message) {
        super(message);
    }
}

