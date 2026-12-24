package com.bridgelabz;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Same design as QuantityLength, but for weight. A weight is never equal to a length.
public class QuantityWeight {

    private final double value;
    private final WeightUnit unit;

    public QuantityWeight(double value, WeightUnit unit) {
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

    public WeightUnit getUnit() {
        return unit;
    }

    private double toBaseUnit() {
        return unit.convertToBaseUnit(value);
    }

    /**
     * Converts a value from one weight unit to another.
     *
     * @param value  the number to convert
     * @param source the unit the value is in now
     * @param target the unit wanted
     * @return the converted value, not rounded
     * @throws IllegalArgumentException if a unit is null or the value is not finite
     */
    public static double convert(double value, WeightUnit source, WeightUnit target) {
        return new QuantityWeight(value, source).convertTo(target).getValue();
    }

    /**
     * Returns this weight in another unit. This object does not change.
     *
     * @throws IllegalArgumentException if the target unit is null
     */
    public QuantityWeight convertTo(WeightUnit target) {
        if (target == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }
        if (target == unit) {
            return this;
        }
        // source unit -> kilograms -> target unit
        return new QuantityWeight(target.convertFromBaseUnit(toBaseUnit()), target);
    }

    /**
     * Adds another weight to this one.
     *
     * @return a new weight in this weight's unit, rounded to two decimal places
     * @throws IllegalArgumentException if the other weight is null
     */
    public QuantityWeight add(QuantityWeight other) {
        return addInUnit(other, unit);
    }

    /**
     * Adds another weight to this one and gives the answer in the chosen unit.
     *
     * @return a new weight in the target unit, rounded to two decimal places
     * @throws IllegalArgumentException if the other weight or the target unit is null
     */
    public QuantityWeight add(QuantityWeight other, WeightUnit target) {
        return addInUnit(other, target);
    }

    // both add methods share this code
    private QuantityWeight addInUnit(QuantityWeight other, WeightUnit target) {
        if (other == null) {
            throw new IllegalArgumentException("Weight to add cannot be null");
        }
        if (target == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }
        double sumInKilograms = toBaseUnit() + other.toBaseUnit();
        return new QuantityWeight(roundToTwoDecimals(target.convertFromBaseUnit(sumInKilograms)), target);
    }

    private static double roundToTwoDecimals(double number) {
        if (!Double.isFinite(number)) {
            return number;
        }
        return BigDecimal.valueOf(number).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    // Decimal conversions leave tiny errors, so weights are compared to 5 decimal places.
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
        QuantityWeight other = (QuantityWeight) obj;
        // compare both weights in kilograms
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
