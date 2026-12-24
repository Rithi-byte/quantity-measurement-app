package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.app.quantitymeasurement.unit.IMeasurable;
import com.app.quantitymeasurement.unit.LengthUnit;
import com.app.quantitymeasurement.unit.VolumeUnit;
import com.app.quantitymeasurement.unit.WeightUnit;
import org.junit.jupiter.api.Test;

class QuantityArithmeticTest {

    private static Quantity<LengthUnit> feet(double value) {
        return new Quantity<>(value, LengthUnit.FEET);
    }

    private static Quantity<LengthUnit> inches(double value) {
        return new Quantity<>(value, LengthUnit.INCHES);
    }

    private static Quantity<WeightUnit> kilograms(double value) {
        return new Quantity<>(value, WeightUnit.KILOGRAM);
    }

    private static Quantity<WeightUnit> grams(double value) {
        return new Quantity<>(value, WeightUnit.GRAM);
    }

    private static Quantity<VolumeUnit> litres(double value) {
        return new Quantity<>(value, VolumeUnit.LITRE);
    }

    private static Quantity<VolumeUnit> millilitres(double value) {
        return new Quantity<>(value, VolumeUnit.MILLILITRE);
    }

    // sums and differences are rounded to two decimal places
    private static void assertQuantity(double value, IMeasurable unit, Quantity<?> actual) {
        assertEquals(value, actual.getValue(), 0.01);
        assertEquals(unit, actual.getUnit());
    }

    // skips the compiler check, to reach the check made while the program runs
    @SuppressWarnings("unchecked")
    private static Quantity<LengthUnit> weightPretendingToBeLength() {
        return (Quantity<LengthUnit>) (Quantity<?>) kilograms(5.0);
    }

    @Test
    void testSubtraction_SameUnit_FeetMinusFeet() {
        assertQuantity(5.0, LengthUnit.FEET, feet(10.0).subtract(feet(5.0)));
    }

    @Test
    void testSubtraction_SameUnit_LitreMinusLitre() {
        assertQuantity(7.0, VolumeUnit.LITRE, litres(10.0).subtract(litres(3.0)));
    }

    @Test
    void testSubtraction_CrossUnit_FeetMinusInches() {
        assertQuantity(9.5, LengthUnit.FEET, feet(10.0).subtract(inches(6.0)));
    }

    @Test
    void testSubtraction_CrossUnit_InchesMinusFeet() {
        assertQuantity(60.0, LengthUnit.INCHES, inches(120.0).subtract(feet(5.0)));
    }

    @Test
    void testSubtraction_ExplicitTargetUnit_Feet() {
        assertQuantity(9.5, LengthUnit.FEET, feet(10.0).subtract(inches(6.0), LengthUnit.FEET));
    }

    @Test
    void testSubtraction_ExplicitTargetUnit_Inches() {
        assertQuantity(114.0, LengthUnit.INCHES, feet(10.0).subtract(inches(6.0), LengthUnit.INCHES));
    }

    @Test
    void testSubtraction_ExplicitTargetUnit_Millilitre() {
        assertQuantity(3000.0, VolumeUnit.MILLILITRE, litres(5.0).subtract(litres(2.0), VolumeUnit.MILLILITRE));
    }

    @Test
    void testSubtraction_ResultingInNegative() {
        assertQuantity(-5.0, LengthUnit.FEET, feet(5.0).subtract(feet(10.0)));
    }

    @Test
    void testSubtraction_ResultingInZero() {
        assertQuantity(0.0, LengthUnit.FEET, feet(10.0).subtract(inches(120.0)));
    }

    @Test
    void testSubtraction_WithZeroOperand() {
        assertQuantity(5.0, LengthUnit.FEET, feet(5.0).subtract(inches(0.0)));
    }

    @Test
    void testSubtraction_WithNegativeValues() {
        assertQuantity(7.0, LengthUnit.FEET, feet(5.0).subtract(feet(-2.0)));
    }

    @Test
    void testSubtraction_NonCommutative() {
        assertQuantity(5.0, LengthUnit.FEET, feet(10.0).subtract(feet(5.0)));
        assertQuantity(-5.0, LengthUnit.FEET, feet(5.0).subtract(feet(10.0)));
    }

    @Test
    void testSubtraction_WithLargeValues() {
        assertQuantity(5e5, WeightUnit.KILOGRAM, kilograms(1e6).subtract(kilograms(5e5)));
    }

    @Test
    void testSubtraction_WithSmallValues() {
        assertQuantity(0.0005, LengthUnit.FEET, feet(0.001).subtract(feet(0.0005)));
    }

    @Test
    void testSubtraction_PrecisionAndRounding() {
        assertEquals(0.67, feet(1.0).subtract(inches(4.0)).getValue());
    }

    @Test
    void testSubtraction_NullOperand() {
        assertThrows(IllegalArgumentException.class, () -> feet(10.0).subtract(null));
    }

    @Test
    void testSubtraction_NullTargetUnit() {
        assertThrows(IllegalArgumentException.class, () -> feet(10.0).subtract(feet(5.0), null));
    }

    @Test
    void testSubtraction_CrossCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> feet(10.0).subtract(weightPretendingToBeLength()));
    }

    @Test
    void testSubtraction_AllMeasurementCategories() {
        assertQuantity(9.5, LengthUnit.FEET, feet(10.0).subtract(inches(6.0)));
        assertQuantity(5.0, WeightUnit.KILOGRAM, kilograms(10.0).subtract(grams(5000.0)));
        assertQuantity(4.5, VolumeUnit.LITRE, litres(5.0).subtract(millilitres(500.0)));
    }

    @Test
    void testSubtraction_ChainedOperations() {
        assertQuantity(7.0, LengthUnit.FEET, feet(10.0).subtract(feet(2.0)).subtract(feet(1.0)));
    }

    @Test
    void testDivision_SameUnit_FeetDividedByFeet() {
        assertEquals(5.0, feet(10.0).divide(feet(2.0)), 1e-9);
    }

    @Test
    void testDivision_SameUnit_LitreDividedByLitre() {
        assertEquals(2.0, litres(10.0).divide(litres(5.0)), 1e-9);
    }

    @Test
    void testDivision_CrossUnit_InchesDividedByFeet() {
        assertEquals(1.0, inches(24.0).divide(feet(2.0)), 1e-9);
    }

    @Test
    void testDivision_CrossUnit_KilogramDividedByGram() {
        assertEquals(1.0, kilograms(2.0).divide(grams(2000.0)), 1e-9);
    }

    @Test
    void testDivision_RatioLessThanOne() {
        assertEquals(0.5, feet(5.0).divide(feet(10.0)), 1e-9);
    }

    @Test
    void testDivision_RatioEqualToOne() {
        assertEquals(1.0, feet(10.0).divide(feet(10.0)), 1e-9);
    }

    @Test
    void testDivision_NonCommutative() {
        assertNotEquals(feet(10.0).divide(feet(5.0)), feet(5.0).divide(feet(10.0)));
    }

    @Test
    void testDivision_ByZero() {
        assertThrows(ArithmeticException.class, () -> feet(10.0).divide(feet(0.0)));
    }

    @Test
    void testDivision_WithLargeRatio() {
        assertEquals(1e6, kilograms(1e6).divide(kilograms(1.0)), 1e-9);
    }

    @Test
    void testDivision_WithSmallRatio() {
        assertEquals(1e-6, kilograms(1.0).divide(kilograms(1e6)), 1e-12);
    }

    @Test
    void testDivision_PrecisionHandling() {
        assertEquals(1.0 / 3.0, feet(1.0).divide(feet(3.0)), 1e-9);
    }

    @Test
    void testDivision_NullOperand() {
        assertThrows(IllegalArgumentException.class, () -> feet(10.0).divide(null));
    }

    @Test
    void testDivision_CrossCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> feet(10.0).divide(weightPretendingToBeLength()));
    }

    @Test
    void testAddition_CrossCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> feet(10.0).add(weightPretendingToBeLength()));
    }

    @Test
    void testDivision_AllMeasurementCategories() {
        assertEquals(1.0, inches(12.0).divide(feet(1.0)), 1e-9);
        assertEquals(2.0, grams(2000.0).divide(kilograms(1.0)), 1e-9);
        assertEquals(1.0, millilitres(1000.0).divide(litres(1.0)), 1e-9);
    }

    @Test
    void testDivision_NonAssociative() {
        double leftFirst = feet(24.0).divide(feet(4.0)) / 2.0;
        double rightFirst = 24.0 / feet(4.0).divide(feet(2.0));
        assertNotEquals(leftFirst, rightFirst);
    }

    @Test
    void testSubtractionAndDivision_Integration() {
        assertEquals(4.0, feet(10.0).subtract(feet(2.0)).divide(feet(2.0)), 1e-9);
    }

    @Test
    void testSubtractionAddition_Inverse() {
        assertEquals(feet(10.0), feet(10.0).add(inches(6.0)).subtract(inches(6.0)));
    }

    @Test
    void testOperations_DoNotChangeOperands() {
        Quantity<LengthUnit> first = feet(10.0);
        Quantity<LengthUnit> second = inches(6.0);
        first.add(second);
        first.subtract(second);
        first.divide(second);
        assertEquals(10.0, first.getValue());
        assertEquals(6.0, second.getValue());
    }
}
