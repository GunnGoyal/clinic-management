package com.clinic.clinic_management.config;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoggingAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException, ServletException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("AccessDeniedHandler: Access denied for request: " + request.getMethod() + " " + request.getRequestURI());
        System.out.println("AccessDeniedHandler: Authentication present: " + (auth != null));
        if (auth != null) {
            System.out.println("AccessDeniedHandler: Principal=" + auth.getName() + ", Authorities=" + auth.getAuthorities());
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.getWriter().write("Access denied");
    }
}
