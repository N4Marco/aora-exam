package com.n4marco.aoraexambackend.core.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String traceId = UUID.randomUUID().toString();
        long startedAt = System.nanoTime();
        response.setHeader("X-Trace-Id", traceId);

        try (var ignored = MDC.putCloseable("traceId", traceId)) {
            int status;
            try {
                filterChain.doFilter(request, response);
                status = response.getStatus();
            } catch (IOException | ServletException | RuntimeException failure) {
                logRequest(request, 500, startedAt);
                throw failure;
            }
            logRequest(request, status, startedAt);
        }
    }

    private void logRequest(HttpServletRequest request, int status, long startedAt) {
        Object route = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
        if (status >= 500) {
            log.error("HTTP {} {} status={} durationMs={}", request.getMethod(), route, status, durationMs);
        } else if (status >= 400) {
            log.warn("HTTP {} {} status={} durationMs={}", request.getMethod(), route, status, durationMs);
        } else {
            log.info("HTTP {} {} status={} durationMs={}", request.getMethod(), route, status, durationMs);
        }
    }
}
