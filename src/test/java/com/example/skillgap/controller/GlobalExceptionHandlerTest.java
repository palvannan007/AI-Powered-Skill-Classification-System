package com.example.skillgap.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalExceptionHandlerTest {

    @Test
    void hidesUnexpectedExceptionDetailsFromApiResponse() {
        String internalDetail = "internal database path";
        var response = new GlobalExceptionHandler().handleGeneralException(new IllegalStateException(internalDetail));

        assertEquals(500, response.getStatusCode().value());
        assertFalse(response.getBody().toString().contains(internalDetail));
    }
}