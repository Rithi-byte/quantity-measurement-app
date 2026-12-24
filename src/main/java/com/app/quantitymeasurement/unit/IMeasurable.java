package com.app.quantitymeasurement.unit;

import java.util.List;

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

    // the category this unit belongs to, such as "LengthUnit"
    default String getMeasurementType() {
        return getClass().getSimpleName();
    }

    /**
     * Finds a unit from its category and name, for example "LengthUnit" and "FEET".
     *
     * @throws IllegalArgumentException if that category has no such unit
     */
    static IMeasurable fromName(String measurementType, String unitName) {
        List<IMeasurable[]> categories = List.of(
                LengthUnit.values(), WeightUnit.values(), VolumeUnit.values(), TemperatureUnit.values());
        for (IMeasurable[] units : categories) {
            for (IMeasurable unit : units) {
                if (unit.getMeasurementType().equals(measurementType) && unit.getUnitName().equals(unitName)) {
                    return unit;
                }
            }
        }
        throw new IllegalArgumentException("Unit must be valid for the specified measurement type");
    }
}
