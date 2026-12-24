package com.app.quantitymeasurement.unit;

// Each unit stores how many kilograms it is equal to, and does its own converting. Kilogram is the base unit.
public enum WeightUnit implements IMeasurable {
    KILOGRAM(1.0),
    GRAM(0.001),
    POUND(0.453592);

    private final double conversionFactor;

    WeightUnit(double conversionFactor) {
        this.conversionFactor = conversionFactor;
    }

    @Override
    public double getConversionFactor() {
        return conversionFactor;
    }

    // this unit -> kilograms
    @Override
    public double convertToBaseUnit(double value) {
        return value * conversionFactor;
    }

    // kilograms -> this unit
    @Override
    public double convertFromBaseUnit(double baseValue) {
        return baseValue / conversionFactor;
    }

    @Override
    public String getUnitName() {
        return name();
    }
}
