package com.app.quantitymeasurement.exception;

import org.springframework.http.HttpStatus;

// An account could not be created. The status is the one the browser gets.
public class AccountException extends RuntimeException {

    private final HttpStatus status;

    public AccountException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
