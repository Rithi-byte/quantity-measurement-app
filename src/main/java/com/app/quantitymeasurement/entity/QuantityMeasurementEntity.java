package com.app.quantitymeasurement.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

// One saved operation: the two inputs, what was done, and the answer or the error.
// The values are set only by the constructors. There are no setters, so a saved record cannot change.
public class QuantityMeasurementEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Double thisValue;
    private String thisUnit;
    private String thisMeasurementType;
    private Double thatValue;
    private String thatUnit;
    private String thatMeasurementType;
    private String operation;
    private Double resultValue;
    private String resultUnit;
    private String resultMeasurementType;
    private String resultString;
    private boolean error;
    private String errorMessage;
    private LocalDateTime createdAt;

    // for operations whose answer is a quantity: convert, add and subtract
    public QuantityMeasurementEntity(
            QuantityDTO first, QuantityDTO second, String operation, QuantityDTO result) {
        this(first, second, operation);
        this.resultValue = result.getValue();
        this.resultUnit = result.getUnit();
        this.resultMeasurementType = result.getMeasurementType();
    }

    // for divide, whose answer is a plain number
    public QuantityMeasurementEntity(QuantityDTO first, QuantityDTO second, String operation, double result) {
        this(first, second, operation);
        this.resultValue = result;
    }

    // for compare, whose answer is true or false
    public QuantityMeasurementEntity(QuantityDTO first, QuantityDTO second, String operation, boolean result) {
        this(first, second, operation);
        this.resultString = String.valueOf(result);
    }

    // for an operation that failed
    public QuantityMeasurementEntity(
            QuantityDTO first, QuantityDTO second, String operation, String errorMessage) {
        this(first, second, operation);
        this.error = true;
        this.errorMessage = errorMessage;
    }

    // for a record read back from the database, where every value is already known
    public QuantityMeasurementEntity(
            Double thisValue, String thisUnit, String thisMeasurementType,
            Double thatValue, String thatUnit, String thatMeasurementType,
            String operation,
            Double resultValue, String resultUnit, String resultMeasurementType, String resultString,
            boolean error, String errorMessage, LocalDateTime createdAt) {
        this.thisValue = thisValue;
        this.thisUnit = thisUnit;
        this.thisMeasurementType = thisMeasurementType;
        this.thatValue = thatValue;
        this.thatUnit = thatUnit;
        this.thatMeasurementType = thatMeasurementType;
        this.operation = operation;
        this.resultValue = resultValue;
        this.resultUnit = resultUnit;
        this.resultMeasurementType = resultMeasurementType;
        this.resultString = resultString;
        this.error = error;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
    }

    private QuantityMeasurementEntity(QuantityDTO first, QuantityDTO second, String operation) {
        this.operation = operation;
        // databases keep six decimal places of a second
        this.createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        if (first != null) {
            this.thisValue = first.getValue();
            this.thisUnit = first.getUnit();
            this.thisMeasurementType = first.getMeasurementType();
        }
        if (second != null) {
            this.thatValue = second.getValue();
            this.thatUnit = second.getUnit();
            this.thatMeasurementType = second.getMeasurementType();
        }
    }

    public Double getThisValue() {
        return thisValue;
    }

    public String getThisUnit() {
        return thisUnit;
    }

    public String getThisMeasurementType() {
        return thisMeasurementType;
    }

    public Double getThatValue() {
        return thatValue;
    }

    public String getThatUnit() {
        return thatUnit;
    }

    public String getThatMeasurementType() {
        return thatMeasurementType;
    }

    public String getOperation() {
        return operation;
    }

    public Double getResultValue() {
        return resultValue;
    }

    public String getResultUnit() {
        return resultUnit;
    }

    public String getResultMeasurementType() {
        return resultMeasurementType;
    }

    public String getResultString() {
        return resultString;
    }

    public boolean isError() {
        return error;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        String inputs = operation + "(" + thisValue + " " + thisUnit + ", " + thatValue + " " + thatUnit + ")";
        if (error) {
            return inputs + " failed: " + errorMessage;
        }
        if (resultString != null) {
            return inputs + " = " + resultString;
        }
        return inputs + " = " + resultValue + (resultUnit == null ? "" : " " + resultUnit);
    }
}
