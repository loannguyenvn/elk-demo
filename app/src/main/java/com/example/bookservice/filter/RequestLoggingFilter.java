package com.example.bookservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

// OncePerRequestFilter guarantees this runs exactly once per HTTP request,
// even across async dispatches.
//
// MDC (Mapped Diagnostic Context) is a thread-local key-value store.
// logstash-logback-encoder automatically picks up every MDC entry and
// adds it as a top-level JSON field — no manual log.info("requestId={}") needed.
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Generate a unique ID for this request. Every log line produced
        // during this request will carry this ID — invaluable for tracing
        // a single request across multiple log entries in Kibana.
        String requestId = UUID.randomUUID().toString();

        // Bonus Task 3: add service name so logs from multiple services
        // can be distinguished in a shared Kibana index.
        MDC.put("requestId", requestId);
        MDC.put("service", "book-service");
        MDC.put("httpMethod", request.getMethod());
        MDC.put("httpPath", request.getRequestURI());

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {
            // Bonus Task 2: log total request duration in milliseconds.
            // This field is searchable in Kibana — great for finding slow requests.
            long durationMs = System.currentTimeMillis() - startTime;
            MDC.put("durationMs", String.valueOf(durationMs));
            MDC.put("httpStatus", String.valueOf(response.getStatus()));

            log.info("Request completed");

            // CRITICAL: always clear MDC after the request.
            // Servlet containers reuse threads (thread pools), so MDC values
            // from one request would leak into the next request on the same thread.
            MDC.clear();
        }
    }
}
