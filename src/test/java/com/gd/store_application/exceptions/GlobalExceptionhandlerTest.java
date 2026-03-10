package com.gd.store_application.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.gd.store_application.dto.ErrorResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

class GlobalExceptionhandlerTest {

    private GlobalExceptionhandler exceptionHandler;
    private WebRequest webRequest;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionhandler();
        webRequest = Mockito.mock(WebRequest.class);
    }

    @Test
    void testHandleResourceNotFoundException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Resource not found");
        ResponseEntity<ErrorResponseDTO> response =
                exceptionHandler.handleResourceNotFoundException(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Resource not found", response.getBody().message());
        assertEquals(404, response.getBody().status());
    }

    @Test
    void testHandleInvalidCredentialException() {
        InvalidCredentialsException ex = new InvalidCredentialsException("Invalid credentials");
        ResponseEntity<ErrorResponseDTO> response =
                exceptionHandler.handleInvalidCredentialException(ex, webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid credentials", response.getBody().message());
        assertEquals(401, response.getBody().status());
    }

    @Test
    void testHandleUserAlreadyExistsException() {
        UserAlreadyExistsException ex = new UserAlreadyExistsException("User exists");
        ResponseEntity<ErrorResponseDTO> response =
                exceptionHandler.handleUserAlreadyExistsException(ex, webRequest);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("User exists", response.getBody().message());
        assertEquals(409, response.getBody().status());
    }

    @Test
    void testHandleInsufficientStockException() {
        InsufficientStockException ex = new InsufficientStockException("Out of stock");
        ResponseEntity<ErrorResponseDTO> response =
                exceptionHandler.handleInsufficientStockException(ex, webRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Out of stock", response.getBody().message());
        assertEquals(400, response.getBody().status());
    }

    @Test
    void testHandleGlobalException() {
        Exception ex = new Exception("Server error");
        ResponseEntity<ErrorResponseDTO> response =
                exceptionHandler.handleGlobalException(ex, webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occured Server error", response.getBody().message());
        assertEquals(500, response.getBody().status());
    }
}
