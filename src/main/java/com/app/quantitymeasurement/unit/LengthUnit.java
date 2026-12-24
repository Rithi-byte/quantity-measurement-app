package com.app.quantitymeasurement.unit;

// Each unit stores how many feet it is equal to, and does its own converting. Feet is the base unit.
public enum LengthUnit implements IMeasurable {
    FEET(1.0),
    INCHES(1.0 / 12.0),
    YARDS(3.0),
    CENTIMETERS(1.0 / 30.48);

    private final double conversionFactor;

    LengthUnit(double conversionFactor) {
        this.conversionFactor = conversionFactor;
    }

    @Override
    public double getConversionFactor() {
        return conversionFactor;
    }

    // this unit -> feet
    @Override
    public double convertToBaseUnit(double value) {
        return value * conversionFactor;
    }

    // feet -> this unit
    @Override
    public double convertFromBaseUnit(double baseValue) {
        return baseValue / conversionFactor;
    }

    @Override
    public String getUnitName() {
        return name();
    }
}
