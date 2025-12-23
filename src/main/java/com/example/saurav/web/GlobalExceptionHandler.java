package com.example.saurav.web;

import com.example.saurav.exception.DownstreamBadRequestException;
import com.example.saurav.exception.DownstreamNotFoundException;
import com.example.saurav.exception.DownstreamServiceException;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.example.saurav.web.CorrelationIdFilter.MDC_KEY;

/**
 * GlobalExceptionHandler is a central place to translate Java exceptions into clean HTTP responses.
 *
 * Why we want it:
 * - Consistent error JSON format for all endpoints
 * - Correct HTTP status codes (400/404/503 etc.)
 * - Easy troubleshooting (include correlation-id)
 *
 * @RestControllerAdvice makes Spring apply it to ALL controllers automatically.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * When employee-service returned 404, our Feign ErrorDecoder threw DownstreamNotFoundException.
     *
     * We convert that to an HTTP 404 for our caller.
     */
    @ExceptionHandler(DownstreamNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(DownstreamNotFoundException ex) {
        return ResponseEntity
                .status(404)
                .body(errorBody("NOT_FOUND", ex.getMessage()));
    }

    /**
     * When employee-service returned 400, our Feign ErrorDecoder threw DownstreamBadRequestException.
     *
     * We convert that to an HTTP 400 for our caller.
     */
    @ExceptionHandler(DownstreamBadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(DownstreamBadRequestException ex) {
        return ResponseEntity
                .status(400)
                .body(errorBody("BAD_REQUEST", ex.getMessage()));
    }

    /**
     * For downstream problems like:
     * - employee-service is down
     * - timeouts / connection refused (fallback)
     * - downstream returned 5xx
     *
     * We return a 502/503 style response.
     * Here we use the status stored in the exception.
     */
    @ExceptionHandler(DownstreamServiceException.class)
    public ResponseEntity<Map<String, Object>> handleDownstreamService(DownstreamServiceException ex) {
        return ResponseEntity
                .status(ex.getStatus())
                .body(errorBody("DOWNSTREAM_ERROR", ex.getMessage()));
    }

    /**
     * Catch-all safety net:
     * If something unexpected happens, we return HTTP 500 with a clean JSON body.
     *
     * In real production, you might NOT expose ex.getMessage() (could leak internals),
     * and instead return a generic message like "Unexpected error".
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleAnyOther(Exception ex) {
        return ResponseEntity
                .status(500)
                .body(errorBody("INTERNAL_ERROR", ex.getMessage()));
    }

    /**
     * Creates a consistent JSON error response body.
     *
     * Why we do it this way:
     * - Every endpoint returns the same shape on errors
     * - Caller can rely on "code" and "message"
     * - timestamp helps debugging
     * - correlation-id helps trace logs across services
     */
    private Map<String, Object> errorBody(String code, String message) {
        Map<String, Object> body = new LinkedHashMap<>(); //LinkedHashMap is used because it keeps the insertion order
        body.put("timestamp", Instant.now().toString());
        body.put("code", code);
        body.put("message", message);

        // Add correlation-id if present so caller can give it to support teams.
        String correlationId = MDC.get(MDC_KEY);
        if (correlationId != null && !correlationId.isBlank()) {
            body.put("correlationId", correlationId);
        }

        return body;
    }
}
