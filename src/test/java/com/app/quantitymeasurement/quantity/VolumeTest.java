package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.unit.LengthUnit;
import com.app.quantitymeasurement.unit.VolumeUnit;
import com.app.quantitymeasurement.unit.WeightUnit;
import org.junit.jupiter.api.Test;

class VolumeTest {

    private static Quantity<VolumeUnit> volume(double value, VolumeUnit unit) {
        return new Quantity<>(value, unit);
    }

    private static void assertVolume(
            double value, VolumeUnit unit, Quantity<VolumeUnit> actual, double epsilon) {
        assertEquals(value, actual.getValue(), epsilon);
        assertEquals(unit, actual.getUnit());
    }

    @Test
    void testEquality_LitreToLitre_SameValue() {
        assertEquals(volume(1.0, VolumeUnit.LITRE), volume(1.0, VolumeUnit.LITRE));
    }

    @Test
    void testEquality_LitreToLitre_DifferentValue() {
        assertNotEquals(volume(1.0, VolumeUnit.LITRE), volume(2.0, VolumeUnit.LITRE));
    }

    @Test
    void testEquality_LitreToMillilitre_EquivalentValue() {
        assertEquals(volume(1.0, VolumeUnit.LITRE), volume(1000.0, VolumeUnit.MILLILITRE));
    }

    @Test
    void testEquality_MillilitreToLitre_EquivalentValue() {
        assertEquals(volume(1000.0, VolumeUnit.MILLILITRE), volume(1.0, VolumeUnit.LITRE));
    }

    @Test
    void testEquality_LitreToGallon_EquivalentValue() {
        assertEquals(volume(1.0, VolumeUnit.LITRE), volume(0.264172, VolumeUnit.GALLON));
    }

    @Test
    void testEquality_GallonToLitre_EquivalentValue() {
        assertEquals(volume(1.0, VolumeUnit.GALLON), volume(3.78541, VolumeUnit.LITRE));
    }

    @Test
    void testEquality_VolumeVsLength_Incompatible() {
        assertFalse(volume(1.0, VolumeUnit.LITRE).equals((Object) new Quantity<>(1.0, LengthUnit.FEET)));
    }

    @Test
    void testEquality_VolumeVsWeight_Incompatible() {
        assertFalse(volume(1.0, VolumeUnit.LITRE).equals((Object) new Quantity<>(1.0, WeightUnit.KILOGRAM)));
    }

    @Test
    void testEquality_NullComparison() {
        assertFalse(volume(1.0, VolumeUnit.LITRE).equals(null));
    }

    @Test
    void testEquality_SameReference() {
        Quantity<VolumeUnit> volume = volume(1.0, VolumeUnit.LITRE);
        assertTrue(volume.equals(volume));
    }

    @Test
    void testEquality_NullUnit() {
        assertThrows(IllegalArgumentException.class, () -> volume(1.0, null));
    }

    @Test
    void testEquality_TransitiveProperty() {
        assertEquals(volume(3.78541, VolumeUnit.LITRE), volume(3785.41, VolumeUnit.MILLILITRE));
        assertEquals(volume(3785.41, VolumeUnit.MILLILITRE), volume(1.0, VolumeUnit.GALLON));
        assertEquals(volume(3.78541, VolumeUnit.LITRE), volume(1.0, VolumeUnit.GALLON));
    }

    @Test
    void testEquality_ZeroValue() {
        assertEquals(volume(0.0, VolumeUnit.LITRE), volume(0.0, VolumeUnit.MILLILITRE));
    }

    @Test
    void testEquality_NegativeVolume() {
        assertEquals(volume(-1.0, VolumeUnit.LITRE), volume(-1000.0, VolumeUnit.MILLILITRE));
    }

    @Test
    void testEquality_LargeVolumeValue() {
        assertEquals(volume(1000000.0, VolumeUnit.MILLILITRE), volume(1000.0, VolumeUnit.LITRE));
    }

    @Test
    void testEquality_SmallVolumeValue() {
        assertEquals(volume(0.001, VolumeUnit.LITRE), volume(1.0, VolumeUnit.MILLILITRE));
    }

    @Test
    void testConversion_LitreToMillilitre() {
        assertVolume(1000.0, VolumeUnit.MILLILITRE, volume(1.0, VolumeUnit.LITRE).convertTo(VolumeUnit.MILLILITRE), 1e-6);
    }

    @Test
    void testConversion_MillilitreToLitre() {
        assertVolume(1.0, VolumeUnit.LITRE, volume(1000.0, VolumeUnit.MILLILITRE).convertTo(VolumeUnit.LITRE), 1e-6);
    }

    @Test
    void testConversion_GallonToLitre() {
        assertVolume(3.78541, VolumeUnit.LITRE, volume(1.0, VolumeUnit.GALLON).convertTo(VolumeUnit.LITRE), 1e-6);
    }

    @Test
    void testConversion_LitreToGallon() {
        assertVolume(1.0, VolumeUnit.GALLON, volume(3.78541, VolumeUnit.LITRE).convertTo(VolumeUnit.GALLON), 1e-6);
    }

    @Test
    void testConversion_MillilitreToGallon() {
        assertVolume(0.264172, VolumeUnit.GALLON, volume(1000.0, VolumeUnit.MILLILITRE).convertTo(VolumeUnit.GALLON), 1e-6);
    }

    @Test
    void testConversion_SameUnit() {
        assertVolume(5.0, VolumeUnit.LITRE, volume(5.0, VolumeUnit.LITRE).convertTo(VolumeUnit.LITRE), 1e-6);
    }

    @Test
    void testConversion_ZeroValue() {
        assertVolume(0.0, VolumeUnit.MILLILITRE, volume(0.0, VolumeUnit.LITRE).convertTo(VolumeUnit.MILLILITRE), 1e-6);
    }

    @Test
    void testConversion_NegativeValue() {
        assertVolume(-1000.0, VolumeUnit.MILLILITRE, volume(-1.0, VolumeUnit.LITRE).convertTo(VolumeUnit.MILLILITRE), 1e-6);
    }

    @Test
    void testConversion_RoundTrip() {
        assertVolume(1.5, VolumeUnit.LITRE,
                volume(1.5, VolumeUnit.LITRE).convertTo(VolumeUnit.MILLILITRE).convertTo(VolumeUnit.LITRE), 1e-6);
    }

    @Test
    void testAddition_SameUnit_LitrePlusLitre() {
        assertVolume(3.0, VolumeUnit.LITRE,
                volume(1.0, VolumeUnit.LITRE).add(volume(2.0, VolumeUnit.LITRE)), 0.01);
    }

    @Test
    void testAddition_SameUnit_MillilitrePlusMillilitre() {
        assertVolume(1000.0, VolumeUnit.MILLILITRE,
                volume(500.0, VolumeUnit.MILLILITRE).add(volume(500.0, VolumeUnit.MILLILITRE)), 0.01);
    }

    @Test
    void testAddition_CrossUnit_LitrePlusMillilitre() {
        assertVolume(2.0, VolumeUnit.LITRE,
                volume(1.0, VolumeUnit.LITRE).add(volume(1000.0, VolumeUnit.MILLILITRE)), 0.01);
    }

    @Test
    void testAddition_CrossUnit_MillilitrePlusLitre() {
        assertVolume(2000.0, VolumeUnit.MILLILITRE,
                volume(1000.0, VolumeUnit.MILLILITRE).add(volume(1.0, VolumeUnit.LITRE)), 0.01);
    }

    @Test
    void testAddition_CrossUnit_GallonPlusLitre() {
        assertVolume(2.0, VolumeUnit.GALLON,
                volume(1.0, VolumeUnit.GALLON).add(volume(3.78541, VolumeUnit.LITRE)), 0.01);
    }

    @Test
    void testAddition_ExplicitTargetUnit_Litre() {
        assertVolume(2.0, VolumeUnit.LITRE,
                volume(1.0, VolumeUnit.LITRE).add(volume(1000.0, VolumeUnit.MILLILITRE), VolumeUnit.LITRE), 0.01);
    }

    @Test
    void testAddition_ExplicitTargetUnit_Millilitre() {
        assertVolume(2000.0, VolumeUnit.MILLILITRE,
                volume(1.0, VolumeUnit.LITRE).add(volume(1000.0, VolumeUnit.MILLILITRE), VolumeUnit.MILLILITRE), 0.01);
    }

    @Test
    void testAddition_ExplicitTargetUnit_Gallon() {
        assertVolume(2.0, VolumeUnit.GALLON,
                volume(3.78541, VolumeUnit.LITRE).add(volume(3.78541, VolumeUnit.LITRE), VolumeUnit.GALLON), 0.01);
    }

    @Test
    void testAddition_Commutativity() {
        assertEquals(volume(1.0, VolumeUnit.LITRE).add(volume(1000.0, VolumeUnit.MILLILITRE)),
                volume(1000.0, VolumeUnit.MILLILITRE).add(volume(1.0, VolumeUnit.LITRE)));
    }

    @Test
    void testAddition_WithZero() {
        assertVolume(5.0, VolumeUnit.LITRE,
                volume(5.0, VolumeUnit.LITRE).add(volume(0.0, VolumeUnit.MILLILITRE)), 0.01);
    }

    @Test
    void testAddition_NegativeValues() {
        assertVolume(3.0, VolumeUnit.LITRE,
                volume(5.0, VolumeUnit.LITRE).add(volume(-2000.0, VolumeUnit.MILLILITRE)), 0.01);
    }

    @Test
    void testAddition_LargeValues() {
        assertVolume(2e6, VolumeUnit.LITRE,
                volume(1e6, VolumeUnit.LITRE).add(volume(1e6, VolumeUnit.LITRE)), 0.01);
    }

    @Test
    void testAddition_SmallValues() {
        assertVolume(0.003, VolumeUnit.LITRE,
                volume(0.001, VolumeUnit.LITRE).add(volume(0.002, VolumeUnit.LITRE)), 0.01);
    }
}
