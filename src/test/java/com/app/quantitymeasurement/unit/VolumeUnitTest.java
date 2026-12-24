package com.app.quantitymeasurement.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VolumeUnitTest {

    @Test
    void testVolumeUnitEnum_ConversionFactors() {
        assertEquals(1.0, VolumeUnit.LITRE.getConversionFactor(), 1e-6);
        assertEquals(0.001, VolumeUnit.MILLILITRE.getConversionFactor(), 1e-6);
        assertEquals(3.78541, VolumeUnit.GALLON.getConversionFactor(), 1e-6);
    }

    @Test
    void testConvertToBaseUnit() {
        assertEquals(5.0, VolumeUnit.LITRE.convertToBaseUnit(5.0), 1e-6);
        assertEquals(1.0, VolumeUnit.MILLILITRE.convertToBaseUnit(1000.0), 1e-6);
        assertEquals(3.78541, VolumeUnit.GALLON.convertToBaseUnit(1.0), 1e-6);
    }

    @Test
    void testConvertFromBaseUnit() {
        assertEquals(2.0, VolumeUnit.LITRE.convertFromBaseUnit(2.0), 1e-6);
        assertEquals(1000.0, VolumeUnit.MILLILITRE.convertFromBaseUnit(1.0), 1e-6);
        assertEquals(1.0, VolumeUnit.GALLON.convertFromBaseUnit(3.78541), 1e-6);
    }
}
