package com.bridgelabz;

import java.math.BigDecimal;
import java.math.RoundingMode;

// One class for every length unit, so feet and inches no longer need separate classes.
public class QuantityLength {

    // Each unit stores how many feet it is equal to. Feet is the base unit.
    public enum LengthUnit {
        FEET(1.0),
        INCHES(1.0 / 12.0),
        YARDS(3.0),
        CENTIMETERS(0.393701 / 12.0);

        private final double conversionFactor;

        LengthUnit(double conversionFactor) {
            this.conversionFactor = conversionFactor;
        }

        public double getConversionFactor() {
            return conversionFactor;
        }
    }

    private final double value;
    private final LengthUnit unit;

    public QuantityLength(double value, LengthUnit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Unit cannot be null");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Value must be a finite number");
        }
        this.value = value;
        this.unit = unit;
    }

    public double getValue() {
        return value;
    }

    public LengthUnit getUnit() {
        return unit;
    }

    private double toBaseUnit() {
        return value * unit.getConversionFactor();
    }

    // Decimal conversions leave tiny errors, so lengths are compared to 5 decimal places.
    private double comparableValue() {
        double base = toBaseUnit();
        if (!Double.isFinite(base)) {
            return base;
        }
        return BigDecimal.valueOf(base).setScale(5, RoundingMode.HALF_UP).doubleValue();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        QuantityLength other = (QuantityLength) obj;
        // compare both lengths in feet
        return Double.compare(comparableValue(), other.comparableValue()) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(comparableValue());
    }

    @Override
    public String toString() {
        return "Quantity(" + value + ", " + unit + ")";
    }
}
