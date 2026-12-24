package com.app.quantitymeasurement.quantity;

import com.app.quantitymeasurement.unit.IMeasurable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.DoubleBinaryOperator;

// One class for every kind of measurement. U is the unit type, such as LengthUnit or WeightUnit.
public class Quantity<U extends IMeasurable> {

    // Each operation carries its own calculation as a lambda. The numbers are already in the base unit.
    enum ArithmeticOperation {
        ADD((a, b) -> a + b),
        SUBTRACT((a, b) -> a - b),
        DIVIDE((a, b) -> {
            if (b == 0.0) {
                throw new ArithmeticException("Divide by zero");
            }
            return a / b;
        });

        private final DoubleBinaryOperator operator;

        ArithmeticOperation(DoubleBinaryOperator operator) {
            this.operator = operator;
        }

        double compute(double first, double second) {
            return operator.applyAsDouble(first, second);
        }
    }

    private final double value;
    private final U unit;

    public Quantity(double value, U unit) {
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

    public U getUnit() {
        return unit;
    }

    private double toBaseUnit() {
        return unit.convertToBaseUnit(value);
    }

    /**
     * Converts a value from one unit to another.
     *
     * @param value  the number to convert
     * @param source the unit the value is in now
     * @param target the unit wanted
     * @return the converted value, not rounded
     * @throws IllegalArgumentException if a unit is null or the value is not finite
     */
    public static <U extends IMeasurable> double convert(double value, U source, U target) {
        return new Quantity<>(value, source).convertTo(target).getValue();
    }

    /**
     * Returns this quantity in another unit. This object does not change.
     *
     * @throws IllegalArgumentException if the target unit is null
     */
    public Quantity<U> convertTo(U target) {
        if (target == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }
        if (target == unit) {
            return this;
        }
        // source unit -> base unit -> target unit
        return new Quantity<>(target.convertFromBaseUnit(toBaseUnit()), target);
    }

    /**
     * Adds another quantity to this one.
     *
     * @return a new quantity in this quantity's unit, rounded to two decimal places
     * @throws IllegalArgumentException if the other quantity is null
     */
    public Quantity<U> add(Quantity<U> other) {
        return add(other, unit);
    }

    /**
     * Adds another quantity to this one and gives the answer in the chosen unit.
     *
     * @return a new quantity in the target unit, rounded to two decimal places
     * @throws IllegalArgumentException if the other quantity or the target unit is null
     */
    public Quantity<U> add(Quantity<U> other, U target) {
        return calculate(other, target, ArithmeticOperation.ADD);
    }

    /**
     * Subtracts another quantity from this one. The order matters: a - b is not the same as b - a.
     *
     * @return a new quantity in this quantity's unit, rounded to two decimal places
     * @throws IllegalArgumentException if the other quantity is null or of a different measurement type
     */
    public Quantity<U> subtract(Quantity<U> other) {
        return subtract(other, unit);
    }

    /**
     * Subtracts another quantity from this one and gives the answer in the chosen unit.
     *
     * @return a new quantity in the target unit, rounded to two decimal places
     * @throws IllegalArgumentException if an argument is null or of a different measurement type
     */
    public Quantity<U> subtract(Quantity<U> other, U target) {
        return calculate(other, target, ArithmeticOperation.SUBTRACT);
    }

    /**
     * Divides this quantity by another. The units cancel out, so the answer is a plain number.
     *
     * @return how many times bigger this quantity is, not rounded
     * @throws IllegalArgumentException if the other quantity is null or of a different measurement type
     * @throws ArithmeticException      if the other quantity is zero
     */
    public double divide(Quantity<U> other) {
        validateArithmeticOperands(other, null, false);
        return performBaseArithmetic(other, ArithmeticOperation.DIVIDE);
    }

    // add and subtract differ only in the operation
    private Quantity<U> calculate(Quantity<U> other, U target, ArithmeticOperation operation) {
        validateArithmeticOperands(other, target, true);
        double baseResult = performBaseArithmetic(other, operation);
        return new Quantity<>(roundToTwoDecimals(target.convertFromBaseUnit(baseResult)), target);
    }

    // The one place where inputs are checked. Values are already known to be finite from the constructor.
    private void validateArithmeticOperands(Quantity<U> other, U target, boolean targetRequired) {
        if (other == null) {
            throw new IllegalArgumentException("Quantity cannot be null");
        }
        if (unit.getClass() != other.unit.getClass()) {
            throw new IllegalArgumentException("Quantities must be of the same measurement type");
        }
        if (targetRequired && target == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }
    }

    // converts both quantities to the base unit and runs the operation
    private double performBaseArithmetic(Quantity<U> other, ArithmeticOperation operation) {
        // temperature stops here with an exception
        unit.validateOperationSupport(operation.name());
        return operation.compute(toBaseUnit(), other.toBaseUnit());
    }

    private static double roundToTwoDecimals(double number) {
        if (!Double.isFinite(number)) {
            return number;
        }
        return BigDecimal.valueOf(number).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    // Decimal conversions leave tiny errors, so quantities are compared to 5 decimal places.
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
        Quantity<?> other = (Quantity<?>) obj;
        // a length can never equal a weight
        if (unit.getClass() != other.unit.getClass()) {
            return false;
        }
        // compare both quantities in the base unit
        return Double.compare(comparableValue(), other.comparableValue()) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(comparableValue());
    }

    @Override
    public String toString() {
        return "Quantity(" + value + ", " + unit.getUnitName() + ")";
    }
}
