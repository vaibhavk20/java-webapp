package com.vfk.javawebapp.config;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {
    private record Window(long start, int count) {}
    private final ConcurrentHashMap<String, Window> attempts = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI().equals("/api/v1/auth/login"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        long now = System.currentTimeMillis();
        Window window = attempts.compute(request.getRemoteAddr(), (ip, old) ->
                old == null || now - old.start() >= 60_000
                        ? new Window(now, 1)
                        : new Window(old.start(), old.count() + 1));

        if (window.count() > 5) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            return;                        // stop here
        }
        chain.doFilter(request, response); // continue
    }
}