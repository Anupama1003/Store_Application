package com.gd.store_application.config;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Collections;
import java.util.Enumeration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoggingInterceptorTest {

    @InjectMocks private LoggingInterceptor loggingInterceptor;

    @Mock private HttpServletRequest request;

    @Mock private HttpServletResponse response;

    @Mock private HttpSession session;

    @Test
    void testPreHandle_WithValidSessionAndUserId() throws Exception {
        // Arrange
        Enumeration<String> headers = Collections.enumeration(Collections.singletonList("Cookie"));
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getHeaderNames()).thenReturn(headers);
        when(request.getHeader("Cookie")).thenReturn("SESSION=12345");

        when(request.getSession(false)).thenReturn(session);
        when(session.getId()).thenReturn("12345");
        when(session.getAttribute("userId")).thenReturn(1L);

        // Act
        boolean result = loggingInterceptor.preHandle(request, response, new Object());

        // Assert
        assertTrue(result);
        verify(request, times(1)).getMethod();
        verify(session, times(1)).getAttribute("userId");
    }

    @Test
    void testPreHandle_WithNoSession() throws Exception {
        // Arrange
        Enumeration<String> headers = Collections.enumeration(Collections.emptyList());
        when(request.getMethod()).thenReturn("POST");
        when(request.getRequestURI()).thenReturn("/api/auth");
        when(request.getHeaderNames()).thenReturn(headers);
        when(request.getSession(false)).thenReturn(null);

        // Act
        boolean result = loggingInterceptor.preHandle(request, response, new Object());

        // Assert
        assertTrue(result);
        verify(request, times(1)).getSession(false);
    }
}
