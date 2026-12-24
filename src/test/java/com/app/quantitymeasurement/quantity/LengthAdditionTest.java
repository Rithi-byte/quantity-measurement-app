package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.app.quantitymeasurement.unit.LengthUnit;
import org.junit.jupiter.api.Test;

class LengthAdditionTest {

    // sums are rounded to two decimal places
    private static final double EPSILON = 0.01;

    private static Quantity<LengthUnit> length(double value, LengthUnit unit) {
        return new Quantity<>(value, unit);
    }

    private static void assertSum(double value, LengthUnit unit, Quantity<LengthUnit> actual) {
        assertEquals(value, actual.getValue(), EPSILON);
        assertEquals(unit, actual.getUnit());
    }

    @Test
    void testAddition_SameUnit_FeetPlusFeet() {
        assertSum(3.0, LengthUnit.FEET, length(1.0, LengthUnit.FEET).add(length(2.0, LengthUnit.FEET)));
    }

    @Test
    void testAddition_SameUnit_InchPlusInch() {
        assertSum(12.0, LengthUnit.INCHES, length(6.0, LengthUnit.INCHES).add(length(6.0, LengthUnit.INCHES)));
    }

    @Test
    void testAddition_CrossUnit_FeetPlusInches() {
        assertSum(2.0, LengthUnit.FEET, length(1.0, LengthUnit.FEET).add(length(12.0, LengthUnit.INCHES)));
    }

    @Test
    void testAddition_CrossUnit_InchPlusFeet() {
        assertSum(24.0, LengthUnit.INCHES, length(12.0, LengthUnit.INCHES).add(length(1.0, LengthUnit.FEET)));
    }

    @Test
    void testAddition_CrossUnit_YardPlusFeet() {
        assertSum(2.0, LengthUnit.YARDS, length(1.0, LengthUnit.YARDS).add(length(3.0, LengthUnit.FEET)));
    }

    @Test
    void testAddition_CrossUnit_CentimeterPlusInch() {
        assertSum(5.08, LengthUnit.CENTIMETERS, length(2.54, LengthUnit.CENTIMETERS).add(length(1.0, LengthUnit.INCHES)));
    }

    @Test
    void testAddition_Commutativity() {
        Quantity<LengthUnit> foot = length(1.0, LengthUnit.FEET);
        Quantity<LengthUnit> inches = length(12.0, LengthUnit.INCHES);
        assertEquals(foot.add(inches), inches.add(foot));
    }

    @Test
    void testAddition_WithZero() {
        assertSum(5.0, LengthUnit.FEET, length(5.0, LengthUnit.FEET).add(length(0.0, LengthUnit.INCHES)));
    }

    @Test
    void testAddition_NegativeValues() {
        assertSum(3.0, LengthUnit.FEET, length(5.0, LengthUnit.FEET).add(length(-2.0, LengthUnit.FEET)));
    }

    @Test
    void testAddition_NullSecondOperand() {
        assertThrows(IllegalArgumentException.class, () -> length(1.0, LengthUnit.FEET).add(null));
    }

    @Test
    void testAddition_LargeValues() {
        assertSum(2e6, LengthUnit.FEET, length(1e6, LengthUnit.FEET).add(length(1e6, LengthUnit.FEET)));
    }

    @Test
    void testAddition_SmallValues() {
        assertSum(0.003, LengthUnit.FEET, length(0.001, LengthUnit.FEET).add(length(0.002, LengthUnit.FEET)));
    }

    @Test
    void testAddition_DoesNotChangeOperands() {
        Quantity<LengthUnit> first = length(1.0, LengthUnit.FEET);
        Quantity<LengthUnit> second = length(12.0, LengthUnit.INCHES);
        first.add(second);
        assertEquals(1.0, first.getValue());
        assertEquals(12.0, second.getValue());
    }
}
