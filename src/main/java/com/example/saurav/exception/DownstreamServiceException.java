package com.example.saurav.exception;

/*
  Generic downstream/system exception.
  Useful for:
  - downstream 5xx (service failing)
  - downstream auth failures 401/403
  - fallback cases (timeouts, connection refused) where we want to return 503
  We keep an HTTP status so GlobalExceptionHandler can return a meaningful response code.
 */

import lombok.Getter;

@Getter
public class DownstreamServiceException extends RuntimeException{
    private final int status;

    public DownstreamServiceException(String message, int status){
        super(message);
        this.status = status;
    }
    public DownstreamServiceException(String message, int status, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

}
