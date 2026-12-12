package com.example.skillgap.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalysisRequestValidationTest {

    @Test
    void rejectsResumeTextAboveMaximumLength() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            AnalysisRequest request = new AnalysisRequest("r".repeat(50_001), "Data Engineer");

            Set<ConstraintViolation<AnalysisRequest>> violations = validator.validate(request);

            assertTrue(violations.stream().anyMatch(violation ->
                    violation.getPropertyPath().toString().equals("resumeText")));
        }
    }
}