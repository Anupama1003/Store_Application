package com.gd.store_application.config; // Or your actual package

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoggingInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(LoggingInterceptor.class);

    @Override
    public boolean preHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        logger.info("--- New Request ---");
        logger.info("Request URI: {} {}", request.getMethod(), request.getRequestURI());

        // Log all headers to see if the Cookie header is present
        Collections.list(request.getHeaderNames())
                .forEach(
                        headerName ->
                                logger.info(
                                        "Header: {} = {}",
                                        headerName,
                                        request.getHeader(headerName)));

        // Check the session
        HttpSession session = request.getSession(false);
        if (session != null) {
            logger.info("Session ID: {}", session.getId());

            // Use the EXACT same key here: "userId"
            Object userId = session.getAttribute("userId");

            if (userId != null) {
                logger.info("Found 'userId' in session: {}", userId);
            } else {
                logger.warn("Session exists, but 'userId' attribute is MISSING!");
            }
        } else {
            logger.warn("No active session found for this request.");
        }
        return true; // Continue with the request
    }
}
