package com.habitflow;



import com.habitflow.DTO.Request.HabitRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HabitRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldRejectBlankHabitName() {
        HabitRequest request = new HabitRequest("", "Read Java");

        var violations = validator.validate(request);

        assertEquals(
                "Habit name is required",
                violations.iterator().next().getMessage()
        );
    }

    @Test
    void shouldRejectHabitNameExceeding100Characters() {
        HabitRequest request = new HabitRequest("A".repeat(101), "Read Java");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldAcceptValidHabitRequest() {
        HabitRequest request = new HabitRequest(
                "Reading",
                "Read Java for 30 minutes"
        );

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectDescriptionExceeding500Characters() {
        HabitRequest request = new HabitRequest(
                "Reading",
                "A".repeat(501)
        );

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());
    }
}