package com.bridgelabz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bridgelabz.QuantityLength.LengthUnit;
import org.junit.jupiter.api.Test;

class QuantityMeasurementAppTest {

    @Test
    void testDemonstrateLengthEquality_EqualLengths() {
        assertTrue(QuantityMeasurementApp.demonstrateLengthEquality(
                new QuantityLength(1.0, LengthUnit.FEET), new QuantityLength(12.0, LengthUnit.INCHES)));
    }

    @Test
    void testDemonstrateLengthEquality_DifferentLengths() {
        assertFalse(QuantityMeasurementApp.demonstrateLengthEquality(
                new QuantityLength(1.0, LengthUnit.FEET), new QuantityLength(1.0, LengthUnit.INCHES)));
    }

    @Test
    void testDemonstrateLengthComparison() {
        assertTrue(QuantityMeasurementApp.demonstrateLengthComparison(
                1.0, LengthUnit.YARDS, 3.0, LengthUnit.FEET));
    }

    @Test
    void testDemonstrateLengthConversion_BothOverloads() {
        QuantityLength expected = new QuantityLength(12.0, LengthUnit.INCHES);
        assertEquals(expected, QuantityMeasurementApp.demonstrateLengthConversion(
                1.0, LengthUnit.FEET, LengthUnit.INCHES));
        assertEquals(expected, QuantityMeasurementApp.demonstrateLengthConversion(
                new QuantityLength(1.0, LengthUnit.FEET), LengthUnit.INCHES));
    }

    @Test
    void testDemonstrateLengthAddition() {
        assertEquals(new QuantityLength(2.0, LengthUnit.FEET), QuantityMeasurementApp.demonstrateLengthAddition(
                new QuantityLength(1.0, LengthUnit.FEET), new QuantityLength(12.0, LengthUnit.INCHES)));
    }

    @Test
    void testDemonstrateLengthAddition_WithTargetUnit() {
        assertEquals(new QuantityLength(24.0, LengthUnit.INCHES), QuantityMeasurementApp.demonstrateLengthAddition(
                new QuantityLength(1.0, LengthUnit.FEET),
                new QuantityLength(12.0, LengthUnit.INCHES),
                LengthUnit.INCHES));
    }
}
