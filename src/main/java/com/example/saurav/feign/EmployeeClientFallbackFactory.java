package com.example.saurav.feign;

import com.example.saurav.exception.DownstreamServiceException;
import com.example.saurav.model.EmployeeDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.net.ConnectException;
import java.net.SocketTimeoutException;

/**
 * FallbackFactory is used when Feign cannot get any HTTP response from downstream.
 *
 * Example scenarios:
 * - employee-service is DOWN (connection refused)
 * - network issue
 * - read timeout (downstream too slow)
 *
 * Why we use FallbackFactory:
 * - it provides the real Throwable cause, so we can log and take proper action
 * - it allows graceful failure (clean error response instead of ugly stack trace)
 */
@Component
public class EmployeeClientFallbackFactory implements FallbackFactory<EmployeeClient> {

    private static final Logger log = LoggerFactory.getLogger(EmployeeClientFallbackFactory.class);

    @Override
    public EmployeeClient create(Throwable cause) {

        // Return an implementation of the EmployeeClient interface.
        // Feign will use this when the real call cannot be made.
        return new EmployeeClient() {

            @Override
            public EmployeeDto getEmployee(String id) {

                // Log the root cause for debugging (timeout vs connection failure etc.)
                log.error("Feign fallback triggered for EmployeeClient.getEmployee(id={}). Cause: {}",
                        id, cause.toString());

                // Optional: detect common root cause types (beginner-friendly)
                if (isTimeout(cause)) {
                    // Downstream is slow / not responding in time
                    throw new DownstreamServiceException(
                            "employee-service is taking too long to respond (timeout). Try again later.",
                            503,
                            cause
                    );
                }

                if (isConnectionRefused(cause)) {
                    // Downstream is not reachable (service may be down)
                    throw new DownstreamServiceException(
                            "employee-service is not reachable (connection issue). Try again later.",
                            503,
                            cause
                    );
                }

                // Default fallback behavior: fail cleanly with 503
                throw new DownstreamServiceException(
                        "employee-service is unavailable. Please retry later.",
                        503,
                        cause
                );
            }
        };
    }

    private boolean isTimeout(Throwable cause) {
        // Sometimes the timeout is wrapped inside other exceptions, so we scan causes.
        return findCause(cause, SocketTimeoutException.class) != null;
    }

    private boolean isConnectionRefused(Throwable cause) {
        return findCause(cause, ConnectException.class) != null;
    }

    private <T extends Throwable> T findCause(Throwable cause, Class<T> type) {
        Throwable current = cause;
        while (current != null) {
            if (type.isInstance(current)) {
                return type.cast(current);
            }
            current = current.getCause();
        }
        return null;
    }
}
