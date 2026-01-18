package com.example.api_gateway.filters;

import com.example.api_gateway.service.SlidingWindowRateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final SlidingWindowRateLimiter rateLimiter;

    public RateLimitFilter(SlidingWindowRateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    private String resolveIdentifier(HttpServletRequest request) {
        String apiKey = request.getHeader("X-API-KEY");
        return apiKey != null ? apiKey : request.getRemoteAddr();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String identifier = resolveIdentifier(request);
        System.out.println("RATE LIMIT FILTER HIT");

        if (!rateLimiter.allowRequest(identifier, 100, 60_000)) {
            response.setStatus(429);
            return;
        }

        filterChain.doFilter(request, response);
    }
}
