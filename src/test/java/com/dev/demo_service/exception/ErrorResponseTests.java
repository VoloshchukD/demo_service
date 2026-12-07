package com.dev.demo_service.exception;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ErrorResponseTests {

    @Test
    void testNoArgsConstructor() {
        ErrorResponse errorResponse = new ErrorResponse();
        assertNotNull(errorResponse);
    }

    @Test
    void testAllArgsConstructor() {
        LocalDateTime timestamp = LocalDateTime.now();
        ErrorResponse errorResponse = new ErrorResponse(
                timestamp,
                404,
                "NOT_FOUND",
                "Product not found",
                "/api/products/999"
        );

        assertEquals(timestamp, errorResponse.getTimestamp());
        assertEquals(404, errorResponse.getStatus());
        assertEquals("NOT_FOUND", errorResponse.getError());
        assertEquals("Product not found", errorResponse.getMessage());
        assertEquals("/api/products/999", errorResponse.getPath());
    }

    @Test
    void testSettersAndGetters() {
        ErrorResponse errorResponse = new ErrorResponse();
        LocalDateTime timestamp = LocalDateTime.now();

        errorResponse.setTimestamp(timestamp);
        errorResponse.setStatus(403);
        errorResponse.setError("FORBIDDEN");
        errorResponse.setMessage("Access is denied");
        errorResponse.setPath("/info");

        assertEquals(timestamp, errorResponse.getTimestamp());
        assertEquals(403, errorResponse.getStatus());
        assertEquals("FORBIDDEN", errorResponse.getError());
        assertEquals("Access is denied", errorResponse.getMessage());
        assertEquals("/info", errorResponse.getPath());
    }
}
