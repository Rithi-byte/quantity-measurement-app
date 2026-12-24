package com.bridgelabz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuantityMeasurementAppTest {

    @Test
    void testDemonstrateLengthEquality_EqualLengths() {
        assertTrue(QuantityMeasurementApp.demonstrateEquality(
                new Quantity<>(1.0, LengthUnit.FEET), new Quantity<>(12.0, LengthUnit.INCHES)));
    }

    @Test
    void testDemonstrateLengthEquality_DifferentLengths() {
        assertFalse(QuantityMeasurementApp.demonstrateEquality(
                new Quantity<>(1.0, LengthUnit.FEET), new Quantity<>(1.0, LengthUnit.INCHES)));
    }

    @Test
    void testDemonstrateLengthConversion() {
        assertEquals(new Quantity<>(12.0, LengthUnit.INCHES), QuantityMeasurementApp.demonstrateConversion(
                new Quantity<>(1.0, LengthUnit.FEET), LengthUnit.INCHES));
    }

    @Test
    void testDemonstrateLengthAddition() {
        assertEquals(new Quantity<>(2.0, LengthUnit.FEET), QuantityMeasurementApp.demonstrateAddition(
                new Quantity<>(1.0, LengthUnit.FEET), new Quantity<>(12.0, LengthUnit.INCHES)));
    }

    @Test
    void testDemonstrateLengthAddition_WithTargetUnit() {
        assertEquals(new Quantity<>(24.0, LengthUnit.INCHES), QuantityMeasurementApp.demonstrateAddition(
                new Quantity<>(1.0, LengthUnit.FEET),
                new Quantity<>(12.0, LengthUnit.INCHES),
                LengthUnit.INCHES));
    }

    @Test
    void testDemonstrateWeightOperations() {
        Quantity<WeightUnit> kilogram = new Quantity<>(1.0, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> grams = new Quantity<>(1000.0, WeightUnit.GRAM);
        Quantity<WeightUnit> twoKilograms = new Quantity<>(2.0, WeightUnit.KILOGRAM);
        assertTrue(QuantityMeasurementApp.demonstrateEquality(kilogram, grams));
        assertEquals(grams, QuantityMeasurementApp.demonstrateConversion(kilogram, WeightUnit.GRAM));
        assertEquals(twoKilograms, QuantityMeasurementApp.demonstrateAddition(kilogram, grams));
        assertEquals(twoKilograms,
                QuantityMeasurementApp.demonstrateAddition(kilogram, grams, WeightUnit.GRAM));
    }

    @Test
    void testDemonstrateSubtractionAndDivision() {
        Quantity<LengthUnit> tenFeet = new Quantity<>(10.0, LengthUnit.FEET);
        Quantity<LengthUnit> sixInches = new Quantity<>(6.0, LengthUnit.INCHES);
        assertEquals(new Quantity<>(9.5, LengthUnit.FEET),
                QuantityMeasurementApp.demonstrateSubtraction(tenFeet, sixInches));
        assertEquals(new Quantity<>(114.0, LengthUnit.INCHES),
                QuantityMeasurementApp.demonstrateSubtraction(tenFeet, sixInches, LengthUnit.INCHES));
        assertEquals(20.0, QuantityMeasurementApp.demonstrateDivision(tenFeet, sixInches), 1e-9);
    }
}
