package com.bridgelabz;

// Every unit enum follows this contract, so Quantity can work with any kind of measurement.
// To add a new category, create an enum that implements this interface. Nothing else has to change.
public interface IMeasurable {

    // how many base units one of this unit is equal to
    double getConversionFactor();

    double convertToBaseUnit(double value);

    double convertFromBaseUnit(double baseValue);

    String getUnitName();
}
