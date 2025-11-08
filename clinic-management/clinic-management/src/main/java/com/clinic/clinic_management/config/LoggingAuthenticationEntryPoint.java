package com.clinic.clinic_management.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoggingAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            org.springframework.security.core.AuthenticationException authException) throws IOException, ServletException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("AuthenticationEntryPoint: Unauthenticated request to: " + request.getMethod() + " " + request.getRequestURI());
        System.out.println("AuthenticationEntryPoint: Authentication present: " + (auth != null));
        if (auth != null) {
            System.out.println("AuthenticationEntryPoint: Principal=" + auth.getName() + ", Authorities=" + auth.getAuthorities());
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("Unauthorized");
    }
}
