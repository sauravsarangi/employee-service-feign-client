package com.example.saurav.feign;

import com.example.saurav.exception.DownstreamBadRequestException;
import com.example.saurav.exception.DownstreamNotFoundException;
import com.example.saurav.exception.DownstreamServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * EmployeeErrorDecoder is called by Feign when a downstream call returns NON-2xx HTTP status.
 *
 * Example:
 * - employee-service returns 404 -> we throw DownstreamNotFoundException
 * - employee-service returns 400 -> we throw DownstreamBadRequestException
 * - employee-service returns 500 -> we throw DownstreamServiceException
 *
 * Why this is best practice:
 * - Keeps your controller/service code clean
 * - Centralizes downstream error mapping in one place
 * - Allows consistent error responses via @ControllerAdvice
 */
public class EmployeeErrorDecoder implements ErrorDecoder {

    /**
     * Default decoder Feign provides. We use it for cases we don't explicitly handle.
     */
    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {

        int status = response.status();

        // Try to extract downstream response body (if present) for better error messages.
        // This is useful when downstream returns {"message":"..."} or text explaining the error.
        String downstreamBody = readBodySafely(response);

        // Build a small, clear message showing where the error came from.
        String baseMsg = "Downstream call failed. methodKey=" + methodKey +
                ", status=" + status +
                (downstreamBody.isBlank() ? "" : ", body=" + downstreamBody);

        // Map important statuses to your custom exceptions.
        if (status == 404) {
            // Means resource not found in employee-service
            return new DownstreamNotFoundException(baseMsg);
        }

        if (status == 400) {
            // Means we sent bad input to employee-service (wrong path param, validation etc.)
            return new DownstreamBadRequestException(baseMsg);
        }

        if (status == 401 || status == 403) {
            // Means auth failed when calling downstream (token missing/invalid, forbidden scopes etc.)
            return new DownstreamServiceException("Downstream authorization failed. " + baseMsg, status);
        }

        if (status >= 500) {
            // 5xx means downstream service is failing.
            // Common pattern: treat this as 502/503 from our service to callers.
            return new DownstreamServiceException("Downstream service error. " + baseMsg, status);
        }

        // For anything else, fall back to Feign's standard behavior.
        return defaultDecoder.decode(methodKey, response);
    }

    /**
     * Reads response body safely (if any). If reading fails, return empty string.
     *
     * NOTE:
     * Some responses may not have a body, or body may already be consumed in rare cases.
     */
    private String readBodySafely(Response response) {
        try {
            if (response.body() == null) return "";
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(response.body().asInputStream(), StandardCharsets.UTF_8))) {
                return br.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            return "";
        }
    }
}
