package com.dev.demo_service.exception;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ValidationErrorResponseTests {

    @Test
    void testNoArgsConstructor() {
        ValidationErrorResponse errorResponse = new ValidationErrorResponse();
        assertNotNull(errorResponse);
    }

    @Test
    void testAllArgsConstructor() {
        LocalDateTime timestamp = LocalDateTime.now();
        Map<String, String> fieldErrors = new HashMap<>();
        fieldErrors.put("name", "Product name is required");
        fieldErrors.put("price", "Product price must be at least 0.01");

        ValidationErrorResponse errorResponse = new ValidationErrorResponse(
                timestamp,
                400,
                "Validation Failed",
                fieldErrors,
                "/api/products"
        );

        assertEquals(timestamp, errorResponse.getTimestamp());
        assertEquals(400, errorResponse.getStatus());
        assertEquals("Validation Failed", errorResponse.getError());
        assertEquals(fieldErrors, errorResponse.getFieldErrors());
        assertEquals("/api/products", errorResponse.getPath());
    }

    @Test
    void testSettersAndGetters() {
        ValidationErrorResponse errorResponse = new ValidationErrorResponse();
        LocalDateTime timestamp = LocalDateTime.now();
        Map<String, String> fieldErrors = new HashMap<>();
        fieldErrors.put("quantity", "Product quantity cannot be negative");

        errorResponse.setTimestamp(timestamp);
        errorResponse.setStatus(400);
        errorResponse.setError("Validation Failed");
        errorResponse.setFieldErrors(fieldErrors);
        errorResponse.setPath("/api/products/1");

        assertEquals(timestamp, errorResponse.getTimestamp());
        assertEquals(400, errorResponse.getStatus());
        assertEquals("Validation Failed", errorResponse.getError());
        assertEquals(fieldErrors, errorResponse.getFieldErrors());
        assertEquals("/api/products/1", errorResponse.getPath());
    }
}
