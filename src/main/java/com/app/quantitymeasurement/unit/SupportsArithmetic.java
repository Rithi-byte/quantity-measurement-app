package com.app.quantitymeasurement.unit;

// Tells whether a unit can be added, subtracted and divided.
@FunctionalInterface
public interface SupportsArithmetic {

    boolean isSupported();
}
