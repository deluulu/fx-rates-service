package com.example.observability.filter;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
@Order(1)
@RequiredArgsConstructor
public class ObservabilityFilter implements Filter {

    private static final String TRACE_ID_HEADER    = "X-Trace-Id";
    private static final String CORRELATION_HEADER = "X-Correlation-ID";

    private final Tracer tracer;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        // Brave's TracingFilter runs before this one and has already opened the server span
        Span currentSpan = tracer.currentSpan();

        // Honour caller's X-Trace-Id; fall back to Micrometer's traceId
        String traceId = Optional.ofNullable(request.getHeader(TRACE_ID_HEADER))
                .orElseGet(() -> currentSpan != null
                        ? currentSpan.context().traceId()
                        : UUID.randomUUID().toString());

        String spanId = currentSpan != null
                ? currentSpan.context().spanId()
                : UUID.randomUUID().toString();

        String correlationId = Optional.ofNullable(request.getHeader(CORRELATION_HEADER))
                .orElseGet(() -> UUID.randomUUID().toString());

        MDC.put("traceId",       traceId);
        MDC.put("spanId",        spanId);
        MDC.put("correlationId", correlationId);

        response.setHeader(TRACE_ID_HEADER,    traceId);
        response.setHeader(CORRELATION_HEADER, correlationId);

        try {
            chain.doFilter(req, res);
        } finally {
            MDC.clear();
        }
    }
}
