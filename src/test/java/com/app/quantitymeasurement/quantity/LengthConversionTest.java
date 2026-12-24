package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.app.quantitymeasurement.unit.LengthUnit;
import org.junit.jupiter.api.Test;

class LengthConversionTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testConversion_FeetToInches() {
        assertEquals(12.0, Quantity.convert(1.0, LengthUnit.FEET, LengthUnit.INCHES), EPSILON);
    }

    @Test
    void testConversion_InchesToFeet() {
        assertEquals(2.0, Quantity.convert(24.0, LengthUnit.INCHES, LengthUnit.FEET), EPSILON);
    }

    @Test
    void testConversion_YardsToInches() {
        assertEquals(36.0, Quantity.convert(1.0, LengthUnit.YARDS, LengthUnit.INCHES), EPSILON);
    }

    @Test
    void testConversion_InchesToYards() {
        assertEquals(2.0, Quantity.convert(72.0, LengthUnit.INCHES, LengthUnit.YARDS), EPSILON);
    }

    @Test
    void testConversion_CentimetersToInches() {
        assertEquals(1.0, Quantity.convert(2.54, LengthUnit.CENTIMETERS, LengthUnit.INCHES), EPSILON);
    }

    @Test
    void testConversion_FeetToYards() {
        assertEquals(2.0, Quantity.convert(6.0, LengthUnit.FEET, LengthUnit.YARDS), EPSILON);
    }

    @Test
    void testConversion_SameUnit() {
        assertEquals(5.0, Quantity.convert(5.0, LengthUnit.FEET, LengthUnit.FEET), EPSILON);
    }

    @Test
    void testConversion_ZeroValue() {
        assertEquals(0.0, Quantity.convert(0.0, LengthUnit.FEET, LengthUnit.INCHES), EPSILON);
    }

    @Test
    void testConversion_NegativeValue() {
        assertEquals(-12.0, Quantity.convert(-1.0, LengthUnit.FEET, LengthUnit.INCHES), EPSILON);
    }

    @Test
    void testConversion_LargeAndSmallValues() {
        assertEquals(12000000.0, Quantity.convert(1000000.0, LengthUnit.FEET, LengthUnit.INCHES), EPSILON);
        assertEquals(0.0012, Quantity.convert(0.0001, LengthUnit.FEET, LengthUnit.INCHES), EPSILON);
    }

    @Test
    void testConversion_RoundTrip_PreservesValue() {
        for (LengthUnit from : LengthUnit.values()) {
            for (LengthUnit to : LengthUnit.values()) {
                double converted = Quantity.convert(7.25, from, to);
                assertEquals(7.25, Quantity.convert(converted, to, from), EPSILON);
            }
        }
    }

    @Test
    void testConversion_InvalidUnit_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> Quantity.convert(1.0, null, LengthUnit.FEET));
        assertThrows(IllegalArgumentException.class,
                () -> Quantity.convert(1.0, LengthUnit.FEET, null));
    }

    @Test
    void testConversion_NaNOrInfinite_Throws() {
        for (double bad : new double[] {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> Quantity.convert(bad, LengthUnit.FEET, LengthUnit.INCHES));
        }
    }

    @Test
    void testConvertTo_DoesNotChangeOriginal() {
        Quantity<LengthUnit> length = new Quantity<>(1.0, LengthUnit.FEET);
        length.convertTo(LengthUnit.INCHES);
        assertEquals(1.0, length.getValue());
        assertEquals(LengthUnit.FEET, length.getUnit());
    }
}
