package com.app.quantitymeasurement.exception;

// Thrown by the service when an operation cannot be done.
public class QuantityMeasurementException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public QuantityMeasurementException(String message) {
        super(message);
    }

    public QuantityMeasurementException(String message, Throwable cause) {
        super(message, cause);
    }
}
