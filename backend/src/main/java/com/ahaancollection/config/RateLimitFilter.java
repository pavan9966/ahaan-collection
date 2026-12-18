package com.ahaancollection.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simple sliding-window per-IP rate limiter for sensitive endpoints
 * (login, OTP, checkout) to mitigate brute-force and bot abuse (NFR-10).
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final AppProperties props;
    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public RateLimitFilter(AppProperties props) {
        this.props = props;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        boolean isSensitive = path.startsWith("/api/auth/") || path.startsWith("/api/checkout");
        if (!isSensitive) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientKey = request.getRemoteAddr() + ":" + path;
        long nowMinute = System.currentTimeMillis() / 60000L;
        WindowCounter counter = counters.compute(clientKey, (k, existing) -> {
            if (existing == null || existing.minute != nowMinute) {
                return new WindowCounter(nowMinute);
            }
            return existing;
        });

        int limit = props.getSecurity().getRateLimitRequestsPerMinute();
        if (counter.count.incrementAndGet() > limit) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":429,\"message\":\"Too many requests. Please wait a minute and try again.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private static class WindowCounter {
        final long minute;
        final AtomicInteger count = new AtomicInteger(0);
        WindowCounter(long minute) { this.minute = minute; }
    }
}
