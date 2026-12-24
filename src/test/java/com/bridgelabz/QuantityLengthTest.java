package com.bridgelabz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bridgelabz.QuantityLength.LengthUnit;
import org.junit.jupiter.api.Test;

class QuantityLengthTest {

    private static QuantityLength feet(double value) {
        return new QuantityLength(value, LengthUnit.FEET);
    }

    private static QuantityLength inches(double value) {
        return new QuantityLength(value, LengthUnit.INCHES);
    }

    @Test
    void testEquality_FeetToFeet_SameValue() {
        assertEquals(feet(1.0), feet(1.0));
    }

    @Test
    void testEquality_InchToInch_SameValue() {
        assertEquals(inches(1.0), inches(1.0));
    }

    @Test
    void testEquality_FeetToInch_EquivalentValue() {
        assertEquals(feet(1.0), inches(12.0));
    }

    @Test
    void testEquality_InchToFeet_EquivalentValue() {
        assertEquals(inches(12.0), feet(1.0));
    }

    @Test
    void testEquality_FeetToFeet_DifferentValue() {
        assertNotEquals(feet(1.0), feet(2.0));
    }

    @Test
    void testEquality_InchToInch_DifferentValue() {
        assertNotEquals(inches(1.0), inches(2.0));
    }

    @Test
    void testEquality_InvalidUnit() {
        assertThrows(IllegalArgumentException.class, () -> LengthUnit.valueOf("LIGHTYEAR"));
    }

    @Test
    void testEquality_NullUnit() {
        assertThrows(IllegalArgumentException.class, () -> new QuantityLength(1.0, null));
    }

    @Test
    void testEquality_InvalidValue() {
        assertThrows(IllegalArgumentException.class, () -> feet(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> feet(Double.POSITIVE_INFINITY));
    }

    @Test
    void testEquality_SameReference() {
        QuantityLength length = feet(1.0);
        assertTrue(length.equals(length));
    }

    @Test
    void testEquality_NullComparison() {
        assertFalse(feet(1.0).equals(null));
    }

    @Test
    void testEquality_DifferentType() {
        assertFalse(feet(1.0).equals((Object) "1.0"));
    }

    @Test
    void testHashCode_EqualLengths() {
        assertEquals(feet(1.0).hashCode(), inches(12.0).hashCode());
    }

    @Test
    void testToString() {
        assertEquals("Quantity(1.0, FEET)", feet(1.0).toString());
    }
}
