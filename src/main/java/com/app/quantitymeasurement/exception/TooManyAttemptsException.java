package com.app.quantitymeasurement.exception;

import org.springframework.security.core.AuthenticationException;

public class TooManyAttemptsException extends AuthenticationException {

    public TooManyAttemptsException(String message) {
        super(message);
    }
}
