package com.app.quantitymeasurement.unit;

import java.util.function.DoubleUnaryOperator;

// Temperature needs a formula instead of one conversion factor. Celsius is the base unit.
public enum TemperatureUnit implements IMeasurable {
    CELSIUS(celsius -> celsius, celsius -> celsius),
    FAHRENHEIT(fahrenheit -> (fahrenheit - 32.0) * 5.0 / 9.0, celsius -> celsius * 9.0 / 5.0 + 32.0),
    KELVIN(kelvin -> kelvin - 273.15, celsius -> celsius + 273.15);

    private final DoubleUnaryOperator toCelsius;
    private final DoubleUnaryOperator fromCelsius;
    private final SupportsArithmetic supportsArithmetic = () -> false;

    TemperatureUnit(DoubleUnaryOperator toCelsius, DoubleUnaryOperator fromCelsius) {
        this.toCelsius = toCelsius;
        this.fromCelsius = fromCelsius;
    }

    // not used for temperature, because the formulas do the converting
    @Override
    public double getConversionFactor() {
        return 1.0;
    }

    @Override
    public double convertToBaseUnit(double value) {
        return toCelsius.applyAsDouble(value);
    }

    @Override
    public double convertFromBaseUnit(double baseValue) {
        return fromCelsius.applyAsDouble(baseValue);
    }

    @Override
    public String getUnitName() {
        return name();
    }

    @Override
    public boolean supportsArithmetic() {
        return supportsArithmetic.isSupported();
    }

    // 100 degrees plus 50 degrees is not a meaningful temperature
    @Override
    public void validateOperationSupport(String operation) {
        throw new UnsupportedOperationException("Temperature does not support " + operation
                + ", because arithmetic on absolute temperatures has no meaning");
    }
}
