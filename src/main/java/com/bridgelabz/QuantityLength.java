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

    /**
     * Converts a value from one length unit to another.
     *
     * @param value  the number to convert
     * @param source the unit the value is in now
     * @param target the unit wanted
     * @return the converted value, not rounded
     * @throws IllegalArgumentException if a unit is null or the value is not finite
     */
    public static double convert(double value, LengthUnit source, LengthUnit target) {
        return new QuantityLength(value, source).convertTo(target).getValue();
    }

    /**
     * Returns this length in another unit. This object does not change.
     *
     * @throws IllegalArgumentException if the target unit is null
     */
    public QuantityLength convertTo(LengthUnit target) {
        if (target == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }
        if (target == unit) {
            return this;
        }
        // source unit -> feet -> target unit
        return new QuantityLength(toBaseUnit() / target.getConversionFactor(), target);
    }

    /**
     * Adds another length to this one.
     *
     * @return a new length in this length's unit, rounded to two decimal places
     * @throws IllegalArgumentException if the other length is null
     */
    public QuantityLength add(QuantityLength other) {
        return addInUnit(other, unit);
    }

    /**
     * Adds another length to this one and gives the answer in the chosen unit.
     *
     * @return a new length in the target unit, rounded to two decimal places
     * @throws IllegalArgumentException if the other length or the target unit is null
     */
    public QuantityLength add(QuantityLength other, LengthUnit target) {
        return addInUnit(other, target);
    }

    // both add methods share this code
    private QuantityLength addInUnit(QuantityLength other, LengthUnit target) {
        if (other == null) {
            throw new IllegalArgumentException("Length to add cannot be null");
        }
        if (target == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }
        double sumInFeet = toBaseUnit() + other.toBaseUnit();
        return new QuantityLength(roundToTwoDecimals(sumInFeet / target.getConversionFactor()), target);
    }

    private static double roundToTwoDecimals(double number) {
        if (!Double.isFinite(number)) {
            return number;
        }
        return BigDecimal.valueOf(number).setScale(2, RoundingMode.HALF_UP).doubleValue();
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
