package com.example.saurav.exception;

/**
 * Thrown when the downstream service returns 400 (bad request).
 * Example: invalid id format, validation error, or wrong query params.
 */

public class DownstreamBadRequestException extends RuntimeException{
    public DownstreamBadRequestException(String message){
        super(message);
    }

    public DownstreamBadRequestException(String message, Throwable cause){
        super(message, cause);
    }
}
