package com.aifitness.bff.service;

import com.aifitness.bff.dto.training.TrainingInputs;
import com.aifitness.bff.exception.BadUserInputException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Validates {@code from}/{@code to} query arguments. */
public final class DateRangeValidator {

    private static final long MAX_DAYS = 366;

    private DateRangeValidator() {
    }

    public static void validate(String from, String to) {
        LocalDate f = TrainingInputs.parseDate(from);
        LocalDate t = TrainingInputs.parseDate(to);
        if (f == null || t == null) {
            throw new BadUserInputException("from and to must be valid ISO dates");
        }
        if (f.isAfter(t)) {
            throw new BadUserInputException("from must not be after to");
        }
        if (ChronoUnit.DAYS.between(f, t) + 1 > MAX_DAYS) {
            throw new BadUserInputException("range must be at most 366 days");
        }
    }
}

