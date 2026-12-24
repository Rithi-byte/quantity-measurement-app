package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.unit.LengthUnit;
import com.app.quantitymeasurement.unit.WeightUnit;
import org.junit.jupiter.api.Test;

class WeightTest {

    private static Quantity<WeightUnit> weight(double value, WeightUnit unit) {
        return new Quantity<>(value, unit);
    }

    private static void assertWeight(double value, WeightUnit unit, Quantity<WeightUnit> actual, double epsilon) {
        assertEquals(value, actual.getValue(), epsilon);
        assertEquals(unit, actual.getUnit());
    }

    @Test
    void testEquality_KilogramToKilogram_SameValue() {
        assertEquals(weight(1.0, WeightUnit.KILOGRAM), weight(1.0, WeightUnit.KILOGRAM));
    }

    @Test
    void testEquality_KilogramToKilogram_DifferentValue() {
        assertNotEquals(weight(1.0, WeightUnit.KILOGRAM), weight(2.0, WeightUnit.KILOGRAM));
    }

    @Test
    void testEquality_GramToGram_SameValue() {
        assertEquals(weight(5.0, WeightUnit.GRAM), weight(5.0, WeightUnit.GRAM));
    }

    @Test
    void testEquality_PoundToPound_SameValue() {
        assertEquals(weight(2.0, WeightUnit.POUND), weight(2.0, WeightUnit.POUND));
    }

    @Test
    void testEquality_KilogramToGram_EquivalentValue() {
        assertEquals(weight(1.0, WeightUnit.KILOGRAM), weight(1000.0, WeightUnit.GRAM));
    }

    @Test
    void testEquality_GramToKilogram_EquivalentValue() {
        assertEquals(weight(1000.0, WeightUnit.GRAM), weight(1.0, WeightUnit.KILOGRAM));
    }

    @Test
    void testEquality_KilogramToPound_EquivalentValue() {
        assertEquals(weight(1.0, WeightUnit.KILOGRAM), weight(2.20462, WeightUnit.POUND));
    }

    @Test
    void testEquality_PoundToGram_EquivalentValue() {
        assertEquals(weight(1.0, WeightUnit.POUND), weight(453.592, WeightUnit.GRAM));
    }

    @Test
    void testEquality_WeightVsLength_Incompatible() {
        assertFalse(weight(1.0, WeightUnit.KILOGRAM).equals((Object) new Quantity<>(1.0, LengthUnit.FEET)));
    }

    @Test
    void testEquality_NullComparison() {
        assertFalse(weight(1.0, WeightUnit.KILOGRAM).equals(null));
    }

    @Test
    void testEquality_SameReference() {
        Quantity<WeightUnit> weight = weight(1.0, WeightUnit.KILOGRAM);
        assertTrue(weight.equals(weight));
    }

    @Test
    void testEquality_NullUnit() {
        assertThrows(IllegalArgumentException.class, () -> new Quantity<>(1.0, null));
    }

    @Test
    void testEquality_InvalidValue() {
        assertThrows(IllegalArgumentException.class, () -> weight(Double.NaN, WeightUnit.KILOGRAM));
    }

    @Test
    void testEquality_TransitiveProperty() {
        assertEquals(weight(1.0, WeightUnit.KILOGRAM), weight(1000.0, WeightUnit.GRAM));
        assertEquals(weight(1000.0, WeightUnit.GRAM), weight(2.20462, WeightUnit.POUND));
        assertEquals(weight(1.0, WeightUnit.KILOGRAM), weight(2.20462, WeightUnit.POUND));
    }

    @Test
    void testEquality_ZeroValue() {
        assertEquals(weight(0.0, WeightUnit.KILOGRAM), weight(0.0, WeightUnit.GRAM));
    }

    @Test
    void testEquality_NegativeWeight() {
        assertEquals(weight(-1.0, WeightUnit.KILOGRAM), weight(-1000.0, WeightUnit.GRAM));
    }

    @Test
    void testEquality_LargeWeightValue() {
        assertEquals(weight(1000000.0, WeightUnit.GRAM), weight(1000.0, WeightUnit.KILOGRAM));
    }

    @Test
    void testEquality_SmallWeightValue() {
        assertEquals(weight(0.001, WeightUnit.KILOGRAM), weight(1.0, WeightUnit.GRAM));
    }

    @Test
    void testHashCode_EqualWeights() {
        assertEquals(weight(1.0, WeightUnit.KILOGRAM).hashCode(), weight(1000.0, WeightUnit.GRAM).hashCode());
    }

    @Test
    void testConversion_PoundToKilogram() {
        assertWeight(1.0, WeightUnit.KILOGRAM, weight(2.20462, WeightUnit.POUND).convertTo(WeightUnit.KILOGRAM), 1e-5);
    }

    @Test
    void testConversion_KilogramToPound() {
        assertWeight(2.20462, WeightUnit.POUND, weight(1.0, WeightUnit.KILOGRAM).convertTo(WeightUnit.POUND), 1e-5);
    }

    @Test
    void testConversion_GramToPound() {
        assertWeight(1.10231, WeightUnit.POUND, weight(500.0, WeightUnit.GRAM).convertTo(WeightUnit.POUND), 1e-5);
    }

    @Test
    void testConversion_SameUnit() {
        assertWeight(5.0, WeightUnit.KILOGRAM, weight(5.0, WeightUnit.KILOGRAM).convertTo(WeightUnit.KILOGRAM), 1e-5);
    }

    @Test
    void testConversion_ZeroValue() {
        assertWeight(0.0, WeightUnit.GRAM, weight(0.0, WeightUnit.KILOGRAM).convertTo(WeightUnit.GRAM), 1e-5);
    }

    @Test
    void testConversion_NegativeValue() {
        assertWeight(-1000.0, WeightUnit.GRAM, weight(-1.0, WeightUnit.KILOGRAM).convertTo(WeightUnit.GRAM), 1e-5);
    }

    @Test
    void testConversion_RoundTrip() {
        assertWeight(1.5, WeightUnit.KILOGRAM,
                weight(1.5, WeightUnit.KILOGRAM).convertTo(WeightUnit.GRAM).convertTo(WeightUnit.KILOGRAM), 1e-6);
    }

    @Test
    void testAddition_SameUnit_KilogramPlusKilogram() {
        assertWeight(3.0, WeightUnit.KILOGRAM,
                weight(1.0, WeightUnit.KILOGRAM).add(weight(2.0, WeightUnit.KILOGRAM)), 0.01);
    }

    @Test
    void testAddition_CrossUnit_KilogramPlusGram() {
        assertWeight(2.0, WeightUnit.KILOGRAM,
                weight(1.0, WeightUnit.KILOGRAM).add(weight(1000.0, WeightUnit.GRAM)), 0.01);
    }

    @Test
    void testAddition_CrossUnit_GramPlusKilogram() {
        assertWeight(1000.0, WeightUnit.GRAM,
                weight(500.0, WeightUnit.GRAM).add(weight(0.5, WeightUnit.KILOGRAM)), 0.01);
    }

    @Test
    void testAddition_CrossUnit_PoundPlusKilogram() {
        assertWeight(4.40924, WeightUnit.POUND,
                weight(2.20462, WeightUnit.POUND).add(weight(1.0, WeightUnit.KILOGRAM)), 0.01);
    }

    @Test
    void testAddition_ExplicitTargetUnit_Gram() {
        assertWeight(2000.0, WeightUnit.GRAM,
                weight(1.0, WeightUnit.KILOGRAM).add(weight(1000.0, WeightUnit.GRAM), WeightUnit.GRAM), 0.01);
    }

    @Test
    void testAddition_ExplicitTargetUnit_Pound() {
        assertWeight(2.0, WeightUnit.POUND,
                weight(1.0, WeightUnit.POUND).add(weight(453.592, WeightUnit.GRAM), WeightUnit.POUND), 0.01);
    }

    @Test
    void testAddition_ExplicitTargetUnit_Kilogram() {
        assertWeight(3.81, WeightUnit.KILOGRAM,
                weight(2.0, WeightUnit.KILOGRAM).add(weight(4.0, WeightUnit.POUND), WeightUnit.KILOGRAM), 0.01);
    }

    @Test
    void testAddition_Commutativity() {
        assertEquals(weight(1.0, WeightUnit.KILOGRAM).add(weight(1000.0, WeightUnit.GRAM)),
                weight(1000.0, WeightUnit.GRAM).add(weight(1.0, WeightUnit.KILOGRAM)));
    }

    @Test
    void testAddition_WithZero() {
        assertWeight(5.0, WeightUnit.KILOGRAM,
                weight(5.0, WeightUnit.KILOGRAM).add(weight(0.0, WeightUnit.GRAM)), 0.01);
    }

    @Test
    void testAddition_NegativeValues() {
        assertWeight(3.0, WeightUnit.KILOGRAM,
                weight(5.0, WeightUnit.KILOGRAM).add(weight(-2000.0, WeightUnit.GRAM)), 0.01);
    }

    @Test
    void testAddition_LargeValues() {
        assertWeight(2e6, WeightUnit.KILOGRAM,
                weight(1e6, WeightUnit.KILOGRAM).add(weight(1e6, WeightUnit.KILOGRAM)), 0.01);
    }

    @Test
    void testAddition_NullOperandOrUnit() {
        Quantity<WeightUnit> weight = weight(1.0, WeightUnit.KILOGRAM);
        assertThrows(IllegalArgumentException.class, () -> weight.add(null));
        assertThrows(IllegalArgumentException.class, () -> weight.add(weight, null));
        assertThrows(IllegalArgumentException.class, () -> weight.convertTo(null));
    }
}
