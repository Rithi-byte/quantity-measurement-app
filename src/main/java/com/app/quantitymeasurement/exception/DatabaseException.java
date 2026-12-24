package com.app.quantitymeasurement.exception;

// Thrown when the database cannot do what was asked. The original SQL error is kept as the cause.
public class DatabaseException extends QuantityMeasurementException {

    private static final long serialVersionUID = 1L;

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
