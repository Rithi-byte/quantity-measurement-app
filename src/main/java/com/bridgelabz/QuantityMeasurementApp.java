package com.bridgelabz;

import com.bridgelabz.QuantityLength.LengthUnit;

public class QuantityMeasurementApp {

    // prints both lengths and whether they are equal
    public static boolean demonstrateLengthEquality(QuantityLength first, QuantityLength second) {
        boolean equal = first.equals(second);
        System.out.println("Input: " + first + " and " + second);
        System.out.println("Output: Equal (" + equal + ")");
        return equal;
    }

    // creates both lengths from raw values and compares them
    public static boolean demonstrateLengthComparison(
            double firstValue, LengthUnit firstUnit, double secondValue, LengthUnit secondUnit) {
        return demonstrateLengthEquality(
                new QuantityLength(firstValue, firstUnit), new QuantityLength(secondValue, secondUnit));
    }

    // converts a raw value
    public static QuantityLength demonstrateLengthConversion(double value, LengthUnit from, LengthUnit to) {
        return demonstrateLengthConversion(new QuantityLength(value, from), to);
    }

    // converts a length that already exists
    public static QuantityLength demonstrateLengthConversion(QuantityLength length, LengthUnit to) {
        QuantityLength converted = length.convertTo(to);
        System.out.println("Input: convert(" + length + ", " + to + ")");
        System.out.println("Output: " + converted);
        return converted;
    }

    public static void main(String[] args) {
        demonstrateLengthComparison(1.0, LengthUnit.FEET, 12.0, LengthUnit.INCHES);

        demonstrateLengthConversion(1.0, LengthUnit.FEET, LengthUnit.INCHES);
        demonstrateLengthConversion(3.0, LengthUnit.YARDS, LengthUnit.FEET);
        demonstrateLengthConversion(36.0, LengthUnit.INCHES, LengthUnit.YARDS);
        demonstrateLengthConversion(1.0, LengthUnit.CENTIMETERS, LengthUnit.INCHES);
        demonstrateLengthConversion(new QuantityLength(0.0, LengthUnit.FEET), LengthUnit.INCHES);
    }
}
