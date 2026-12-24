package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.app.quantitymeasurement.unit.LengthUnit;
import org.junit.jupiter.api.Test;

class LengthAdditionTargetUnitTest {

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
    void testAddition_ExplicitTargetUnit_Feet() {
        assertSum(2.0, LengthUnit.FEET,
                length(1.0, LengthUnit.FEET).add(length(12.0, LengthUnit.INCHES), LengthUnit.FEET));
    }

    @Test
    void testAddition_ExplicitTargetUnit_Inches() {
        assertSum(24.0, LengthUnit.INCHES,
                length(1.0, LengthUnit.FEET).add(length(12.0, LengthUnit.INCHES), LengthUnit.INCHES));
    }

    @Test
    void testAddition_ExplicitTargetUnit_Yards() {
        assertSum(0.667, LengthUnit.YARDS,
                length(1.0, LengthUnit.FEET).add(length(12.0, LengthUnit.INCHES), LengthUnit.YARDS));
    }

    @Test
    void testAddition_ExplicitTargetUnit_Centimeters() {
        assertSum(5.08, LengthUnit.CENTIMETERS,
                length(1.0, LengthUnit.INCHES).add(length(1.0, LengthUnit.INCHES), LengthUnit.CENTIMETERS));
    }

    @Test
    void testAddition_ExplicitTargetUnit_SameAsFirstOperand() {
        assertSum(3.0, LengthUnit.YARDS,
                length(2.0, LengthUnit.YARDS).add(length(3.0, LengthUnit.FEET), LengthUnit.YARDS));
    }

    @Test
    void testAddition_ExplicitTargetUnit_SameAsSecondOperand() {
        assertSum(9.0, LengthUnit.FEET,
                length(2.0, LengthUnit.YARDS).add(length(3.0, LengthUnit.FEET), LengthUnit.FEET));
    }

    @Test
    void testAddition_ExplicitTargetUnit_Commutativity() {
        Quantity<LengthUnit> foot = length(1.0, LengthUnit.FEET);
        Quantity<LengthUnit> inches = length(12.0, LengthUnit.INCHES);
        assertEquals(foot.add(inches, LengthUnit.YARDS), inches.add(foot, LengthUnit.YARDS));
    }

    @Test
    void testAddition_ExplicitTargetUnit_WithZero() {
        assertSum(1.667, LengthUnit.YARDS,
                length(5.0, LengthUnit.FEET).add(length(0.0, LengthUnit.INCHES), LengthUnit.YARDS));
    }

    @Test
    void testAddition_ExplicitTargetUnit_NegativeValues() {
        assertSum(36.0, LengthUnit.INCHES,
                length(5.0, LengthUnit.FEET).add(length(-2.0, LengthUnit.FEET), LengthUnit.INCHES));
    }

    @Test
    void testAddition_ExplicitTargetUnit_NullTargetUnit() {
        assertThrows(IllegalArgumentException.class,
                () -> length(1.0, LengthUnit.FEET).add(length(12.0, LengthUnit.INCHES), null));
    }

    @Test
    void testAddition_ExplicitTargetUnit_NullOperand() {
        assertThrows(IllegalArgumentException.class,
                () -> length(1.0, LengthUnit.FEET).add(null, LengthUnit.FEET));
    }

    @Test
    void testAddition_ExplicitTargetUnit_LargeToSmallScale() {
        assertSum(18000.0, LengthUnit.INCHES,
                length(1000.0, LengthUnit.FEET).add(length(500.0, LengthUnit.FEET), LengthUnit.INCHES));
    }

    @Test
    void testAddition_ExplicitTargetUnit_SmallToLargeScale() {
        assertSum(0.667, LengthUnit.YARDS,
                length(12.0, LengthUnit.INCHES).add(length(12.0, LengthUnit.INCHES), LengthUnit.YARDS));
    }

    @Test
    void testAddition_ExplicitTargetUnit_AllUnitCombinations() {
        for (LengthUnit first : LengthUnit.values()) {
            for (LengthUnit second : LengthUnit.values()) {
                for (LengthUnit target : LengthUnit.values()) {
                    double expected = Quantity.convert(3.0, first, target)
                            + Quantity.convert(4.0, second, target);
                    assertSum(expected, target, length(3.0, first).add(length(4.0, second), target));
                }
            }
        }
    }
}
