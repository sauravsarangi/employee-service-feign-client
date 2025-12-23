package com.example.saurav.feign;

import feign.Logger;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;

import static com.example.saurav.web.CorrelationIdFilter.HEADER;
import static com.example.saurav.web.CorrelationIdFilter.MDC_KEY;

/**
 * Feign configuration class.
 *
 * Why we need this:
 * - Feign is a generic HTTP client; in real microservices we want consistent behavior:
 *   1) propagate tracing headers (correlation-id) for end-to-end log tracing
 *   2) map downstream HTTP errors to meaningful exceptions (instead of messy Feign exceptions)
 *   3) control logging level (avoid logging sensitive data in production)
 *
 * This config is referenced from @FeignClient(configuration = EmployeeFeignConfig.class).
 */
public class EmployeeFeignConfig {

    /**
     * Adds the current request's correlation-id to every outgoing Feign request.
     *
     * How it works:
     * - Our CorrelationIdFilter puts the correlationId into MDC (thread-local logging context)
     * - This interceptor reads it from MDC and attaches it as a header to the outgoing call
     *
     * Result:
     * - client-service logs and employee-service logs share the same ID
     * - debugging becomes "search logs for one id"
     */
    @Bean
    public RequestInterceptor correlationIdInterceptor() {
        return requestTemplate -> {
            String correlationId = MDC.get(MDC_KEY);
            if (correlationId != null && !correlationId.isBlank()) {
                requestTemplate.header(HEADER, correlationId);
            }
        };
    }

    /**
     * Plug-in our custom ErrorDecoder.
     *
     * Without this:
     * - Feign throws generic exceptions for non-2xx responses and callers must decode them.
     *
     * With this:
     * - 404 can become DownstreamNotFoundException
     * - 400 can become DownstreamBadRequestException
     * - 5xx can become DownstreamServiceException
     *
     * This keeps controller/service logic clean.
     */
    @Bean
    public ErrorDecoder errorDecoder() {
        return new EmployeeErrorDecoder();
    }

    /**
     * Feign logging level.
     *
     * BASIC = logs request method + URL + response status (+ time).
     * FULL  = logs headers + body (use ONLY in dev; can leak PII/secrets).
     *
     * In production, BASIC is usually safest.
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }
}
