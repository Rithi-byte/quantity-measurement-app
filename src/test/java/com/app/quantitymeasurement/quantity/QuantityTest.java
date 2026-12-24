package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.unit.IMeasurable;
import com.app.quantitymeasurement.unit.LengthUnit;
import com.app.quantitymeasurement.unit.WeightUnit;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class QuantityTest {

    // a category made only for this test, to show that Quantity needs no change
    private enum TimeUnit implements IMeasurable {
        SECOND(1.0),
        MINUTE(60.0);

        private final double conversionFactor;

        TimeUnit(double conversionFactor) {
            this.conversionFactor = conversionFactor;
        }

        @Override
        public double getConversionFactor() {
            return conversionFactor;
        }

        @Override
        public double convertToBaseUnit(double value) {
            return value * conversionFactor;
        }

        @Override
        public double convertFromBaseUnit(double baseValue) {
            return baseValue / conversionFactor;
        }

        @Override
        public String getUnitName() {
            return name();
        }
    }

    @Test
    void testIMeasurableInterface_LengthAndWeightUnits() {
        for (IMeasurable unit : new IMeasurable[] {LengthUnit.INCHES, WeightUnit.GRAM}) {
            double base = unit.convertToBaseUnit(6.0);
            assertEquals(6.0 * unit.getConversionFactor(), base, 1e-9);
            assertEquals(6.0, unit.convertFromBaseUnit(base), 1e-9);
        }
        assertEquals("INCHES", LengthUnit.INCHES.getUnitName());
        assertEquals("GRAM", WeightUnit.GRAM.getUnitName());
    }

    @Test
    void testGenericQuantity_Equality() {
        assertEquals(new Quantity<>(1.0, LengthUnit.FEET), new Quantity<>(12.0, LengthUnit.INCHES));
        assertEquals(new Quantity<>(1.0, WeightUnit.KILOGRAM), new Quantity<>(1000.0, WeightUnit.GRAM));
    }

    @Test
    void testCrossCategoryPrevention_LengthVsWeight() {
        Quantity<?> length = new Quantity<>(1.0, LengthUnit.FEET);
        Quantity<?> weight = new Quantity<>(1.0, WeightUnit.KILOGRAM);
        assertNotEquals(length, weight);
        assertNotEquals(weight, length);
    }

    @Test
    void testConstructorValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Quantity<>(1.0, null));
        assertThrows(IllegalArgumentException.class, () -> new Quantity<>(Double.NaN, LengthUnit.FEET));
        assertThrows(IllegalArgumentException.class, () -> new Quantity<>(Double.NEGATIVE_INFINITY, WeightUnit.GRAM));
    }

    @Test
    void testHashCode_WorksInSet() {
        Set<Quantity<?>> quantities = new HashSet<>(Arrays.asList(
                new Quantity<>(1.0, LengthUnit.FEET),
                new Quantity<>(12.0, LengthUnit.INCHES),
                new Quantity<>(1.0, WeightUnit.KILOGRAM)));
        assertEquals(2, quantities.size());
    }

    @Test
    void testScalability_NewUnitEnumIntegration() {
        Quantity<TimeUnit> minute = new Quantity<>(1.0, TimeUnit.MINUTE);
        Quantity<TimeUnit> seconds = new Quantity<>(60.0, TimeUnit.SECOND);
        assertEquals(minute, seconds);
        assertEquals(60.0, minute.convertTo(TimeUnit.SECOND).getValue());
        assertEquals(2.0, minute.add(seconds).getValue());
        assertEquals("TimeUnit", TimeUnit.MINUTE.getMeasurementType());
    }

    @Test
    void testImmutability_AllFieldsAreFinal() {
        assertTrue(Arrays.stream(Quantity.class.getDeclaredFields())
                .filter(field -> !field.isSynthetic())
                .allMatch(field -> Modifier.isFinal(field.getModifiers())));
    }

    @Test
    void testEquals_ContractPreservation() {
        Quantity<LengthUnit> yard = new Quantity<>(1.0, LengthUnit.YARDS);
        Quantity<LengthUnit> feet = new Quantity<>(3.0, LengthUnit.FEET);
        Quantity<LengthUnit> inches = new Quantity<>(36.0, LengthUnit.INCHES);
        assertTrue(yard.equals(yard));
        assertTrue(yard.equals(feet) && feet.equals(yard));
        assertTrue(feet.equals(inches) && yard.equals(inches));
        assertFalse(yard.equals(null));
    }
}
