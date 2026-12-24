package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.unit.LengthUnit;
import org.junit.jupiter.api.Test;

class LengthEqualityTest {

    private static Quantity<LengthUnit> feet(double value) {
        return new Quantity<>(value, LengthUnit.FEET);
    }

    private static Quantity<LengthUnit> inches(double value) {
        return new Quantity<>(value, LengthUnit.INCHES);
    }

    private static Quantity<LengthUnit> yards(double value) {
        return new Quantity<>(value, LengthUnit.YARDS);
    }

    private static Quantity<LengthUnit> centimeters(double value) {
        return new Quantity<>(value, LengthUnit.CENTIMETERS);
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
        assertThrows(IllegalArgumentException.class, () -> new Quantity<>(1.0, null));
    }

    @Test
    void testEquality_InvalidValue() {
        assertThrows(IllegalArgumentException.class, () -> feet(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> feet(Double.POSITIVE_INFINITY));
    }

    @Test
    void testEquality_SameReference() {
        Quantity<LengthUnit> length = feet(1.0);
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

    @Test
    void testEquality_YardToYard_SameValue() {
        assertEquals(yards(1.0), yards(1.0));
    }

    @Test
    void testEquality_YardToYard_DifferentValue() {
        assertNotEquals(yards(1.0), yards(2.0));
    }

    @Test
    void testEquality_YardToFeet_EquivalentValue() {
        assertEquals(yards(1.0), feet(3.0));
    }

    @Test
    void testEquality_FeetToYard_EquivalentValue() {
        assertEquals(feet(3.0), yards(1.0));
    }

    @Test
    void testEquality_YardToInches_EquivalentValue() {
        assertEquals(yards(1.0), inches(36.0));
    }

    @Test
    void testEquality_InchesToYard_EquivalentValue() {
        assertEquals(inches(36.0), yards(1.0));
    }

    @Test
    void testEquality_YardToFeet_NonEquivalentValue() {
        assertNotEquals(yards(1.0), feet(2.0));
    }

    @Test
    void testEquality_CentimetersToCentimeters_SameValue() {
        assertEquals(centimeters(2.0), centimeters(2.0));
    }

    @Test
    void testEquality_CentimetersToInches_EquivalentValue() {
        assertEquals(centimeters(1.0), inches(0.393701));
        assertEquals(inches(0.393701), centimeters(1.0));
    }

    @Test
    void testEquality_CentimetersToFeet_NonEquivalentValue() {
        assertNotEquals(centimeters(1.0), feet(1.0));
    }

    @Test
    void testEquality_MultiUnit_TransitiveProperty() {
        assertEquals(yards(1.0), feet(3.0));
        assertEquals(feet(3.0), inches(36.0));
        assertEquals(yards(1.0), inches(36.0));
    }

    @Test
    void testEquality_YardWithNullUnit() {
        assertThrows(IllegalArgumentException.class, () -> new Quantity<>(3.0, null));
    }

    @Test
    void testEquality_YardSameReference() {
        Quantity<LengthUnit> length = yards(1.0);
        assertTrue(length.equals(length));
    }

    @Test
    void testEquality_YardNullComparison() {
        assertFalse(yards(1.0).equals(null));
    }

    @Test
    void testEquality_CentimetersSameReference() {
        Quantity<LengthUnit> length = centimeters(1.0);
        assertTrue(length.equals(length));
    }

    @Test
    void testEquality_CentimetersNullComparison() {
        assertFalse(centimeters(1.0).equals(null));
    }

    @Test
    void testEquality_AllUnits_ComplexScenario() {
        assertEquals(yards(2.0), feet(6.0));
        assertEquals(feet(6.0), inches(72.0));
        assertEquals(yards(2.0), inches(72.0));
    }

    @Test
    void testHashCode_AcrossAllUnits() {
        assertEquals(yards(1.0).hashCode(), inches(36.0).hashCode());
        assertEquals(centimeters(1.0).hashCode(), inches(0.393701).hashCode());
    }
}
