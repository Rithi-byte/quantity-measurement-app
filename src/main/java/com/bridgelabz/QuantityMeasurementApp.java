package com.bridgelabz;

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

    // prints both weights and whether they are equal
    public static boolean demonstrateWeightEquality(QuantityWeight first, QuantityWeight second) {
        boolean equal = first.equals(second);
        System.out.println("Input: " + first + " and " + second);
        System.out.println("Output: Equal (" + equal + ")");
        return equal;
    }

    public static QuantityWeight demonstrateWeightConversion(QuantityWeight weight, WeightUnit to) {
        QuantityWeight converted = weight.convertTo(to);
        System.out.println("Input: convert(" + weight + ", " + to + ")");
        System.out.println("Output: " + converted);
        return converted;
    }

    // adds two weights, the answer is in the first weight's unit
    public static QuantityWeight demonstrateWeightAddition(QuantityWeight first, QuantityWeight second) {
        QuantityWeight sum = first.add(second);
        System.out.println("Input: add(" + first + ", " + second + ")");
        System.out.println("Output: " + sum);
        return sum;
    }

    // adds two weights, the answer is in the target unit
    public static QuantityWeight demonstrateWeightAddition(
            QuantityWeight first, QuantityWeight second, WeightUnit target) {
        QuantityWeight sum = first.add(second, target);
        System.out.println("Input: add(" + first + ", " + second + ", " + target + ")");
        System.out.println("Output: " + sum);
        return sum;
    }

    public static void main(String[] args) {
        QuantityLength oneFoot = new QuantityLength(1.0, LengthUnit.FEET);
        QuantityLength twelveInches = new QuantityLength(12.0, LengthUnit.INCHES);
        demonstrateLengthEquality(oneFoot, twelveInches);
        demonstrateLengthConversion(oneFoot, LengthUnit.INCHES);
        demonstrateLengthAddition(oneFoot, twelveInches);

        QuantityWeight oneKilogram = new QuantityWeight(1.0, WeightUnit.KILOGRAM);
        QuantityWeight thousandGrams = new QuantityWeight(1000.0, WeightUnit.GRAM);
        demonstrateWeightEquality(oneKilogram, thousandGrams);
        demonstrateWeightEquality(oneKilogram, new QuantityWeight(2.20462, WeightUnit.POUND));
        demonstrateWeightConversion(oneKilogram, WeightUnit.GRAM);
        demonstrateWeightConversion(new QuantityWeight(2.0, WeightUnit.POUND), WeightUnit.KILOGRAM);
        demonstrateWeightAddition(oneKilogram, thousandGrams);
        demonstrateWeightAddition(oneKilogram, thousandGrams, WeightUnit.GRAM);

        System.out.println("1 kilogram equals 1 foot: " + oneKilogram.equals((Object) oneFoot));
    }
}
