package com.bridgelabz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bridgelabz.QuantityMeasurementApp.Feet;
import com.bridgelabz.QuantityMeasurementApp.Inches;
import org.junit.jupiter.api.Test;

class QuantityMeasurementAppTest {

    @Test
    void testFeetEquality_SameValue() {
        assertTrue(new Feet(1.0).equals(new Feet(1.0)), "1.0 ft should equal 1.0 ft");
    }

    @Test
    void testFeetEquality_DifferentValue() {
        assertFalse(new Feet(1.0).equals(new Feet(2.0)), "1.0 ft should not equal 2.0 ft");
    }

    @Test
    void testFeetEquality_NullComparison() {
        assertFalse(new Feet(1.0).equals(null), "a measurement should not equal null");
    }

    @Test
    void testFeetEquality_NonNumericInput() {
        assertFalse(new Feet(1.0).equals((Object) "1.0"), "a measurement should not equal text");
    }

    @Test
    void testFeetEquality_SameReference() {
        Feet feet = new Feet(1.0);
        assertTrue(feet.equals(feet), "a measurement should equal itself");
    }

    @Test
    void testFeetEquality_EqualObjectsHaveSameHashCode() {
        assertEquals(new Feet(1.0).hashCode(), new Feet(1.0).hashCode());
    }

    @Test
    void testInchesEquality_SameValue() {
        assertTrue(new Inches(1.0).equals(new Inches(1.0)), "1.0 inch should equal 1.0 inch");
    }

    @Test
    void testInchesEquality_DifferentValue() {
        assertFalse(new Inches(1.0).equals(new Inches(2.0)), "1.0 inch should not equal 2.0 inch");
    }

    @Test
    void testInchesEquality_NullComparison() {
        assertFalse(new Inches(1.0).equals(null), "a measurement should not equal null");
    }

    @Test
    void testInchesEquality_NonNumericInput() {
        assertFalse(new Inches(1.0).equals((Object) "1.0"), "a measurement should not equal text");
    }

    @Test
    void testInchesEquality_SameReference() {
        Inches inches = new Inches(1.0);
        assertTrue(inches.equals(inches), "a measurement should equal itself");
    }

    @Test
    void testInchesEquality_EqualObjectsHaveSameHashCode() {
        assertEquals(new Inches(1.0).hashCode(), new Inches(1.0).hashCode());
    }

    @Test
    void testAreFeetEqual() {
        assertTrue(QuantityMeasurementApp.areFeetEqual(1.0, 1.0));
        assertFalse(QuantityMeasurementApp.areFeetEqual(1.0, 2.0));
    }

    @Test
    void testAreInchesEqual() {
        assertTrue(QuantityMeasurementApp.areInchesEqual(1.0, 1.0));
        assertFalse(QuantityMeasurementApp.areInchesEqual(1.0, 2.0));
    }

    @Test
    void testFeetAndInchesAreDifferentTypes() {
        assertFalse(new Feet(1.0).equals((Object) new Inches(1.0)));
    }
}
