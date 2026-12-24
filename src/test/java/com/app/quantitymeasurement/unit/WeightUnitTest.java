package com.app.quantitymeasurement.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WeightUnitTest {

    @Test
    void testWeightUnitEnum_ConversionFactors() {
        assertEquals(1.0, WeightUnit.KILOGRAM.getConversionFactor(), 1e-6);
        assertEquals(0.001, WeightUnit.GRAM.getConversionFactor(), 1e-6);
        assertEquals(0.453592, WeightUnit.POUND.getConversionFactor(), 1e-6);
    }

    @Test
    void testConvertToBaseUnit() {
        assertEquals(5.0, WeightUnit.KILOGRAM.convertToBaseUnit(5.0), 1e-6);
        assertEquals(1.0, WeightUnit.GRAM.convertToBaseUnit(1000.0), 1e-6);
        assertEquals(0.453592, WeightUnit.POUND.convertToBaseUnit(1.0), 1e-6);
    }

    @Test
    void testConvertFromBaseUnit() {
        assertEquals(2.0, WeightUnit.KILOGRAM.convertFromBaseUnit(2.0), 1e-6);
        assertEquals(1000.0, WeightUnit.GRAM.convertFromBaseUnit(1.0), 1e-6);
        assertEquals(1.0, WeightUnit.POUND.convertFromBaseUnit(0.453592), 1e-6);
    }
}
