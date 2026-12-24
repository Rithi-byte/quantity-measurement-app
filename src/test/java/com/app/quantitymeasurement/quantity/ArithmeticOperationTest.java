package com.app.quantitymeasurement.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.app.quantitymeasurement.quantity.Quantity.ArithmeticOperation;
import com.app.quantitymeasurement.unit.LengthUnit;
import com.app.quantitymeasurement.unit.WeightUnit;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class ArithmeticOperationTest {

    private static final Quantity<LengthUnit> TEN_FEET = new Quantity<>(10.0, LengthUnit.FEET);

    private static void assertSameMessage(String message, List<Executable> calls) {
        for (Executable call : calls) {
            assertEquals(message, assertThrows(IllegalArgumentException.class, call).getMessage());
        }
    }

    @Test
    void testArithmeticOperation_Add_EnumComputation() {
        assertEquals(15.0, ArithmeticOperation.ADD.compute(10.0, 5.0));
    }

    @Test
    void testArithmeticOperation_Subtract_EnumComputation() {
        assertEquals(5.0, ArithmeticOperation.SUBTRACT.compute(10.0, 5.0));
    }

    @Test
    void testArithmeticOperation_Divide_EnumComputation() {
        assertEquals(3.5, ArithmeticOperation.DIVIDE.compute(7.0, 2.0));
    }

    @Test
    void testArithmeticOperation_DivideByZero_EnumThrows() {
        assertThrows(ArithmeticException.class, () -> ArithmeticOperation.DIVIDE.compute(10.0, 0.0));
    }

    @Test
    void testValidation_NullOperand_ConsistentAcrossOperations() {
        assertSameMessage("Quantity cannot be null", List.of(
                () -> TEN_FEET.add(null),
                () -> TEN_FEET.subtract(null),
                () -> TEN_FEET.divide(null)));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testValidation_CrossCategory_ConsistentAcrossOperations() {
        Quantity<LengthUnit> weight =
                (Quantity<LengthUnit>) (Quantity<?>) new Quantity<>(5.0, WeightUnit.KILOGRAM);
        assertSameMessage("Quantities must be of the same measurement type", List.of(
                () -> TEN_FEET.add(weight),
                () -> TEN_FEET.subtract(weight),
                () -> TEN_FEET.divide(weight)));
    }

    @Test
    void testValidation_NullTargetUnit_AddSubtractReject() {
        assertSameMessage("Target unit cannot be null", List.of(
                () -> TEN_FEET.add(TEN_FEET, null),
                () -> TEN_FEET.subtract(TEN_FEET, null)));
    }

    @Test
    void testRounding_AddSubtract_TwoDecimalPlaces() {
        Quantity<LengthUnit> fourInches = new Quantity<>(4.0, LengthUnit.INCHES);
        assertEquals(10.33, TEN_FEET.add(fourInches).getValue());
        assertEquals(9.67, TEN_FEET.subtract(fourInches).getValue());
    }

    @Test
    void testRounding_Divide_NoRounding() {
        assertEquals(10.0 / 3.0, TEN_FEET.divide(new Quantity<>(3.0, LengthUnit.FEET)));
    }

    @Test
    void testArithmetic_Chain_Operations() {
        Quantity<LengthUnit> twoFeet = new Quantity<>(2.0, LengthUnit.FEET);
        assertEquals(5.0, TEN_FEET.add(twoFeet).subtract(twoFeet).divide(twoFeet), 1e-9);
    }

    @Test
    void testHelpers_PrivateVisibility() {
        List<String> helpers = List.of("calculate", "validateArithmeticOperands", "performBaseArithmetic");
        assertEquals(3, Arrays.stream(Quantity.class.getDeclaredMethods())
                .filter(method -> helpers.contains(method.getName()))
                .filter(method -> Modifier.isPrivate(method.getModifiers()))
                .count());
    }
}
