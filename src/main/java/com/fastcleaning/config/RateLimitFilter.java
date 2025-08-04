package com.fastcleaning.config;

import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// @Component - Temporarily disabled to fix authentication issues
public class RateLimitFilter extends OncePerRequestFilter {

    @Autowired
    private Bucket rateLimitBucket;

    @Autowired
    private Bucket authRateLimitBucket;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // Temporarily disable rate limiting to fix authentication issues
        filterChain.doFilter(request, response);
    }
} 