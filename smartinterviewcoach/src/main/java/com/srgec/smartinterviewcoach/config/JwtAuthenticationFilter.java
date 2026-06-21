package com.srgec.smartinterviewcoach.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // Skip logging for static resources and h2 console
        String path = request.getRequestURI();
        if (path.contains("/h2-console") || path.contains("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String authHeader = request.getHeader("Authorization");
        System.out.println("🔵 Request Path: " + path);
        System.out.println("🔵 Auth Header: " + authHeader);
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("🔵 No Bearer token found, continuing...");
            filterChain.doFilter(request, response);
            return;
        }
        
        String token = authHeader.substring(7);
        System.out.println("🔵 Token (first 20 chars): " + token.substring(0, Math.min(20, token.length())) + "...");
        
        if (!jwtService.validateToken(token)) {
            System.out.println("❌ Invalid token!");
            filterChain.doFilter(request, response);
            return;
        }
        
        String email = jwtService.extractEmail(token);
        System.out.println("✅ Email extracted from token: " + email);
        
        UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(email, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        System.out.println("✅ Authentication set for: " + email);
        filterChain.doFilter(request, response);
    }
}