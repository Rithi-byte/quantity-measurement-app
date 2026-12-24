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

    // adds two lengths, the answer is in the first length's unit
    public static QuantityLength demonstrateLengthAddition(QuantityLength first, QuantityLength second) {
        QuantityLength sum = first.add(second);
        System.out.println("Input: add(" + first + ", " + second + ")");
        System.out.println("Output: " + sum);
        return sum;
    }

    // adds two lengths, the answer is in the target unit
    public static QuantityLength demonstrateLengthAddition(
            QuantityLength first, QuantityLength second, LengthUnit target) {
        QuantityLength sum = first.add(second, target);
        System.out.println("Input: add(" + first + ", " + second + ", " + target + ")");
        System.out.println("Output: " + sum);
        return sum;
    }

    public static void main(String[] args) {
        QuantityLength oneFoot = new QuantityLength(1.0, LengthUnit.FEET);
        QuantityLength twelveInches = new QuantityLength(12.0, LengthUnit.INCHES);
        QuantityLength oneYard = new QuantityLength(1.0, LengthUnit.YARDS);

        demonstrateLengthEquality(oneFoot, twelveInches);
        demonstrateLengthConversion(oneFoot, LengthUnit.INCHES);
        demonstrateLengthAddition(oneFoot, twelveInches);

        demonstrateLengthAddition(oneFoot, twelveInches, LengthUnit.FEET);
        demonstrateLengthAddition(oneFoot, twelveInches, LengthUnit.INCHES);
        demonstrateLengthAddition(oneFoot, twelveInches, LengthUnit.YARDS);
        demonstrateLengthAddition(oneYard, new QuantityLength(3.0, LengthUnit.FEET), LengthUnit.YARDS);
        demonstrateLengthAddition(new QuantityLength(36.0, LengthUnit.INCHES), oneYard, LengthUnit.FEET);
    }
}
