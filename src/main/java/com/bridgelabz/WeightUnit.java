package com.bridgelabz;

// Each unit stores how many kilograms it is equal to, and does its own converting. Kilogram is the base unit.
public enum WeightUnit {
    KILOGRAM(1.0),
    GRAM(0.001),
    POUND(0.453592);

    private final double conversionFactor;

    WeightUnit(double conversionFactor) {
        this.conversionFactor = conversionFactor;
    }

    public double getConversionFactor() {
        return conversionFactor;
    }

    // this unit -> kilograms
    public double convertToBaseUnit(double value) {
        return value * conversionFactor;
    }

    // kilograms -> this unit
    public double convertFromBaseUnit(double baseValue) {
        return baseValue / conversionFactor;
    }
}
