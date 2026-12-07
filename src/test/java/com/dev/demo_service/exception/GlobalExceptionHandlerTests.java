package com.dev.demo_service.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTests {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesValidationExceptionWithSingleError() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        FieldError fieldError = new FieldError("productRequest", "name", "Product name is required");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(List.of(fieldError));
        when(request.getRequestURI()).thenReturn("/api/products");

        ResponseEntity<ValidationErrorResponse> response = handler.handleValidationExceptions(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        ValidationErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(400, body.getStatus());
        assertEquals("Validation Failed", body.getError());
        assertEquals("/api/products", body.getPath());
        assertNotNull(body.getTimestamp());

        assertEquals(1, body.getFieldErrors().size());
        assertEquals("Product name is required", body.getFieldErrors().get("name"));
    }

    @Test
    void handlesValidationExceptionWithMultipleErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        FieldError nameError = new FieldError("productRequest", "name", "Product name is required");
        FieldError priceError = new FieldError("productRequest", "price", "Product price must be at least 0.01");
        FieldError quantityError = new FieldError("productRequest", "quantity", "Product quantity cannot be negative");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(List.of(nameError, priceError, quantityError));
        when(request.getRequestURI()).thenReturn("/api/products/123");

        ResponseEntity<ValidationErrorResponse> response = handler.handleValidationExceptions(ex, request);

        assertNotNull(response);
        ValidationErrorResponse body = response.getBody();
        assertNotNull(body);

        assertEquals(3, body.getFieldErrors().size());
        assertEquals("Product name is required", body.getFieldErrors().get("name"));
        assertEquals("Product price must be at least 0.01", body.getFieldErrors().get("price"));
        assertEquals("Product quantity cannot be negative", body.getFieldErrors().get("quantity"));
        assertEquals("/api/products/123", body.getPath());
    }

    @Test
    void handlesResponseStatusException() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/products/999");

        ResponseEntity<ErrorResponse> response = handler.handleResponseStatusException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(404, body.getStatus());
        assertEquals("404 NOT_FOUND", body.getError());
        assertEquals("Product not found", body.getMessage());
        assertEquals("/api/products/999", body.getPath());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void handlesAccessDeniedException() {
        AccessDeniedException ex = new AccessDeniedException("Access denied");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/info");

        ResponseEntity<ErrorResponse> response = handler.handleAccessDeniedException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

        ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(403, body.getStatus());
        assertEquals("FORBIDDEN", body.getError());
        assertEquals("Access is denied", body.getMessage());
        assertEquals("/info", body.getPath());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void handlesGenericException() {
        Exception ex = new RuntimeException("Unexpected error");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/products/1");

        ResponseEntity<ErrorResponse> response = handler.handleGenericException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(500, body.getStatus());
        assertEquals("INTERNAL_SERVER_ERROR", body.getError());
        assertEquals("An unexpected error occurred", body.getMessage());
        assertEquals("/api/products/1", body.getPath());
        assertNotNull(body.getTimestamp());
    }
}
