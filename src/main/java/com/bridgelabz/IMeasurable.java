package com.bridgelabz;

// Every unit enum follows this contract, so Quantity can work with any kind of measurement.
// To add a new category, create an enum that implements this interface. Nothing else has to change.
public interface IMeasurable {

    // most units support arithmetic, so this is the default answer
    SupportsArithmetic supportsArithmetic = () -> true;

    // how many base units one of this unit is equal to
    double getConversionFactor();

    double convertToBaseUnit(double value);

    double convertFromBaseUnit(double baseValue);

    String getUnitName();

    default boolean supportsArithmetic() {
        return supportsArithmetic.isSupported();
    }

    // does nothing by default; units that cannot do arithmetic override this and throw an exception
    default void validateOperationSupport(String operation) {
    }
}
