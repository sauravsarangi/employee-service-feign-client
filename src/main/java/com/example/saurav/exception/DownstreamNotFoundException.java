package com.example.saurav.exception;

/**
 * Thrown when the downstream service returns 404 (resource not found).
 * Example: employee-service could not find employee for the given id.
 */

public class DownstreamNotFoundException extends RuntimeException{
    public DownstreamNotFoundException(String message){
        super(message);
    }

    public DownstreamNotFoundException(String message, Throwable cause){
        super(message, cause);
    }
}
