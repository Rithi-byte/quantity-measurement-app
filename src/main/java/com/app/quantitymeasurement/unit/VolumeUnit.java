package com.app.quantitymeasurement.unit;

// Each unit stores how many litres it is equal to, and does its own converting. Litre is the base unit.
public enum VolumeUnit implements IMeasurable {
    LITRE(1.0),
    MILLILITRE(0.001),
    GALLON(3.78541);

    private final double conversionFactor;

    VolumeUnit(double conversionFactor) {
        this.conversionFactor = conversionFactor;
    }

    @Override
    public double getConversionFactor() {
        return conversionFactor;
    }

    // this unit -> litres
    @Override
    public double convertToBaseUnit(double value) {
        return value * conversionFactor;
    }

    // litres -> this unit
    @Override
    public double convertFromBaseUnit(double baseValue) {
        return baseValue / conversionFactor;
    }

    @Override
    public String getUnitName() {
        return name();
    }
}
