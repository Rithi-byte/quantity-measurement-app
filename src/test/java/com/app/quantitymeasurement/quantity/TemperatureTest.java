package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.unit.IMeasurable;
import com.app.quantitymeasurement.unit.LengthUnit;
import com.app.quantitymeasurement.unit.TemperatureUnit;
import com.app.quantitymeasurement.unit.VolumeUnit;
import com.app.quantitymeasurement.unit.WeightUnit;
import org.junit.jupiter.api.Test;

class TemperatureTest {

    private static Quantity<TemperatureUnit> temperature(double value, TemperatureUnit unit) {
        return new Quantity<>(value, unit);
    }

    private static void assertConverts(double value, TemperatureUnit from, double expected, TemperatureUnit to) {
        Quantity<TemperatureUnit> actual = temperature(value, from).convertTo(to);
        assertEquals(expected, actual.getValue(), 1e-6);
        assertEquals(to, actual.getUnit());
    }

    @Test
    void testTemperatureEquality_CelsiusToCelsius_SameValue() {
        assertEquals(temperature(0.0, TemperatureUnit.CELSIUS), temperature(0.0, TemperatureUnit.CELSIUS));
    }

    @Test
    void testTemperatureEquality_FahrenheitToFahrenheit_SameValue() {
        assertEquals(temperature(32.0, TemperatureUnit.FAHRENHEIT), temperature(32.0, TemperatureUnit.FAHRENHEIT));
    }

    @Test
    void testTemperatureEquality_KelvinToKelvin_SameValue() {
        assertEquals(temperature(300.0, TemperatureUnit.KELVIN), temperature(300.0, TemperatureUnit.KELVIN));
    }

    @Test
    void testTemperatureEquality_CelsiusToFahrenheit_0Celsius32Fahrenheit() {
        assertEquals(temperature(0.0, TemperatureUnit.CELSIUS), temperature(32.0, TemperatureUnit.FAHRENHEIT));
    }

    @Test
    void testTemperatureEquality_CelsiusToFahrenheit_100Celsius212Fahrenheit() {
        assertEquals(temperature(100.0, TemperatureUnit.CELSIUS), temperature(212.0, TemperatureUnit.FAHRENHEIT));
    }

    @Test
    void testTemperatureEquality_CelsiusToFahrenheit_Negative40Equal() {
        assertEquals(temperature(-40.0, TemperatureUnit.CELSIUS), temperature(-40.0, TemperatureUnit.FAHRENHEIT));
    }

    @Test
    void testTemperatureEquality_CelsiusToKelvin() {
        assertEquals(temperature(0.0, TemperatureUnit.CELSIUS), temperature(273.15, TemperatureUnit.KELVIN));
        assertEquals(temperature(100.0, TemperatureUnit.CELSIUS), temperature(373.15, TemperatureUnit.KELVIN));
    }

    @Test
    void testTemperatureEquality_AbsoluteZero() {
        assertEquals(temperature(-273.15, TemperatureUnit.CELSIUS), temperature(0.0, TemperatureUnit.KELVIN));
        assertEquals(temperature(-459.67, TemperatureUnit.FAHRENHEIT), temperature(0.0, TemperatureUnit.KELVIN));
    }

    @Test
    void testTemperatureEquality_SymmetricProperty() {
        assertEquals(temperature(50.0, TemperatureUnit.CELSIUS), temperature(122.0, TemperatureUnit.FAHRENHEIT));
        assertEquals(temperature(122.0, TemperatureUnit.FAHRENHEIT), temperature(50.0, TemperatureUnit.CELSIUS));
    }

    @Test
    void testTemperatureEquality_ReflexiveProperty() {
        Quantity<TemperatureUnit> value = temperature(25.0, TemperatureUnit.CELSIUS);
        assertTrue(value.equals(value));
    }

    @Test
    void testTemperatureDifferentValuesInequality() {
        assertNotEquals(temperature(50.0, TemperatureUnit.CELSIUS), temperature(100.0, TemperatureUnit.CELSIUS));
    }

    @Test
    void testTemperatureConversion_CelsiusToFahrenheit_VariousValues() {
        assertConverts(50.0, TemperatureUnit.CELSIUS, 122.0, TemperatureUnit.FAHRENHEIT);
        assertConverts(-20.0, TemperatureUnit.CELSIUS, -4.0, TemperatureUnit.FAHRENHEIT);
        assertConverts(0.0, TemperatureUnit.CELSIUS, 32.0, TemperatureUnit.FAHRENHEIT);
        assertConverts(1000.0, TemperatureUnit.CELSIUS, 1832.0, TemperatureUnit.FAHRENHEIT);
    }

    @Test
    void testTemperatureConversion_FahrenheitToCelsius_VariousValues() {
        assertConverts(122.0, TemperatureUnit.FAHRENHEIT, 50.0, TemperatureUnit.CELSIUS);
        assertConverts(-4.0, TemperatureUnit.FAHRENHEIT, -20.0, TemperatureUnit.CELSIUS);
        assertConverts(32.0, TemperatureUnit.FAHRENHEIT, 0.0, TemperatureUnit.CELSIUS);
    }

    @Test
    void testTemperatureConversion_Kelvin() {
        assertConverts(273.15, TemperatureUnit.KELVIN, 0.0, TemperatureUnit.CELSIUS);
        assertConverts(0.0, TemperatureUnit.CELSIUS, 273.15, TemperatureUnit.KELVIN);
        assertConverts(212.0, TemperatureUnit.FAHRENHEIT, 373.15, TemperatureUnit.KELVIN);
    }

    @Test
    void testTemperatureConversion_SameUnit() {
        assertConverts(25.0, TemperatureUnit.CELSIUS, 25.0, TemperatureUnit.CELSIUS);
    }

    @Test
    void testTemperatureConversion_RoundTrip_PreservesValue() {
        for (TemperatureUnit from : TemperatureUnit.values()) {
            for (TemperatureUnit to : TemperatureUnit.values()) {
                assertEquals(36.6, temperature(36.6, from).convertTo(to).convertTo(from).getValue(), 1e-6);
            }
        }
    }

    @Test
    void testTemperatureUnsupportedOperation_Add() {
        assertThrows(UnsupportedOperationException.class,
                () -> temperature(100.0, TemperatureUnit.CELSIUS).add(temperature(50.0, TemperatureUnit.CELSIUS)));
    }

    @Test
    void testTemperatureUnsupportedOperation_Subtract() {
        assertThrows(UnsupportedOperationException.class,
                () -> temperature(100.0, TemperatureUnit.CELSIUS).subtract(temperature(50.0, TemperatureUnit.CELSIUS)));
    }

    @Test
    void testTemperatureUnsupportedOperation_Divide() {
        assertThrows(UnsupportedOperationException.class,
                () -> temperature(100.0, TemperatureUnit.CELSIUS).divide(temperature(50.0, TemperatureUnit.CELSIUS)));
    }

    @Test
    void testTemperatureCrossUnitAdditionAttempt() {
        assertThrows(UnsupportedOperationException.class,
                () -> temperature(100.0, TemperatureUnit.CELSIUS).add(temperature(50.0, TemperatureUnit.FAHRENHEIT)));
    }

    @Test
    void testTemperatureValidateOperationSupport_ErrorMessage() {
        UnsupportedOperationException error = assertThrows(UnsupportedOperationException.class,
                () -> TemperatureUnit.CELSIUS.validateOperationSupport("addition"));
        assertTrue(error.getMessage().startsWith("Temperature does not support addition"));
    }

    @Test
    void testTemperatureVsOtherCategories_Incompatible() {
        Quantity<?> celsius = temperature(50.0, TemperatureUnit.CELSIUS);
        assertNotEquals(celsius, new Quantity<>(50.0, LengthUnit.FEET));
        assertNotEquals(celsius, new Quantity<>(50.0, WeightUnit.KILOGRAM));
        assertNotEquals(celsius, new Quantity<>(50.0, VolumeUnit.LITRE));
    }

    @Test
    void testOperationSupportMethods() {
        for (TemperatureUnit unit : TemperatureUnit.values()) {
            assertFalse(unit.supportsArithmetic());
        }
        for (IMeasurable unit : new IMeasurable[] {LengthUnit.FEET, WeightUnit.KILOGRAM, VolumeUnit.LITRE}) {
            assertTrue(unit.supportsArithmetic());
            assertDoesNotThrow(() -> unit.validateOperationSupport("addition"));
        }
    }

    @Test
    void testTemperatureUnit_NameAndConversionFactor() {
        assertEquals("CELSIUS", TemperatureUnit.CELSIUS.getUnitName());
        assertEquals(1.0, TemperatureUnit.KELVIN.getConversionFactor());
    }

    @Test
    void testTemperatureNullValidation() {
        assertThrows(IllegalArgumentException.class, () -> temperature(100.0, null));
        assertFalse(temperature(100.0, TemperatureUnit.CELSIUS).equals(null));
    }
}
