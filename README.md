# employee-service-feign-client

A Spring Boot microservice that demonstrates **OpenFeign best practices** for calling a downstream REST service (`employee-service`) in a clean, production-style way.

## What it demonstrates (best practices)
- **Declarative Feign client** (`EmployeeClient`)  
  Define downstream calls as a simple Java interface (no manual RestTemplate/WebClient boilerplate).

- **Central Feign configuration** (`EmployeeFeignConfig`)  
  One place to apply cross-cutting concerns for all outgoing Feign calls:
    - `RequestInterceptor` to propagate headers (ex: `X-Correlation-Id`)
    - `Logger.Level` control for safe logging
    - `ErrorDecoder` registration for consistent downstream error mapping

- **HTTP error translation via `ErrorDecoder`** (`EmployeeErrorDecoder`)  
  Converts downstream non-2xx HTTP responses into meaningful, typed exceptions:
    - `400` → `DownstreamBadRequestException`
    - `404` → `DownstreamNotFoundException`
    - `5xx` → `DownstreamServiceException`

- **Network failure handling via `FallbackFactory`** (`EmployeeClientFallbackFactory`)  
  Handles cases where there is **no HTTP response at all** (timeout, connection refused, DNS/network issues) and fails cleanly with a controlled exception.

- **Consistent API error responses** (`GlobalExceptionHandler` using `@RestControllerAdvice`)  
  Converts internal exceptions into a predictable JSON error response format (error code, message, timestamp, correlationId) so callers get stable contracts.

- **End-to-end request tracing** (`CorrelationIdFilter`)  
  Ensures every request has a correlation id, stores it in MDC for logs, and propagates it to downstream calls for easier troubleshooting across services.

## How it works (high level)
1. Incoming request hits this service
2. Correlation id is created/propagated and stored in MDC
3. Feign client calls `employee-service`
4. If downstream returns non-2xx → `ErrorDecoder` maps to custom exceptions
5. If downstream is unreachable/timeout → `FallbackFactory` triggers
6. `GlobalExceptionHandler` returns clean, consistent JSON error response to caller

## Key endpoints
- `GET /api/client/employees/{id}` → proxies the call to employee-service via Feign
- `GET /api/client/ping` → quick sanity endpoint
