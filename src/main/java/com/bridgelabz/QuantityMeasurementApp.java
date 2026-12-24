package com.bridgelabz;

// The same demonstration methods work for length, weight and any other measurement.
public class QuantityMeasurementApp {

    public static <U extends IMeasurable> boolean demonstrateEquality(Quantity<U> first, Quantity<U> second) {
        boolean equal = first.equals(second);
        System.out.println("Input: " + first + " and " + second);
        System.out.println("Output: Equal (" + equal + ")");
        return equal;
    }

    public static <U extends IMeasurable> Quantity<U> demonstrateConversion(Quantity<U> quantity, U target) {
        Quantity<U> converted = quantity.convertTo(target);
        System.out.println("Input: convert(" + quantity + ", " + target.getUnitName() + ")");
        System.out.println("Output: " + converted);
        return converted;
    }

    // the answer is in the first quantity's unit
    public static <U extends IMeasurable> Quantity<U> demonstrateAddition(Quantity<U> first, Quantity<U> second) {
        return demonstrateAddition(first, second, first.getUnit());
    }

    // the answer is in the target unit
    public static <U extends IMeasurable> Quantity<U> demonstrateAddition(
            Quantity<U> first, Quantity<U> second, U target) {
        Quantity<U> sum = first.add(second, target);
        System.out.println("Input: add(" + first + ", " + second + ", " + target.getUnitName() + ")");
        System.out.println("Output: " + sum);
        return sum;
    }

    public static void main(String[] args) {
        System.out.println("--- Length ---");
        Quantity<LengthUnit> oneFoot = new Quantity<>(1.0, LengthUnit.FEET);
        Quantity<LengthUnit> twelveInches = new Quantity<>(12.0, LengthUnit.INCHES);
        demonstrateEquality(oneFoot, twelveInches);
        demonstrateConversion(oneFoot, LengthUnit.INCHES);
        demonstrateAddition(oneFoot, twelveInches);

        System.out.println("--- Weight ---");
        Quantity<WeightUnit> oneKilogram = new Quantity<>(1.0, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> thousandGrams = new Quantity<>(1000.0, WeightUnit.GRAM);
        demonstrateEquality(oneKilogram, thousandGrams);
        demonstrateConversion(oneKilogram, WeightUnit.GRAM);
        demonstrateAddition(oneKilogram, thousandGrams, WeightUnit.KILOGRAM);

        System.out.println("--- Volume ---");
        Quantity<VolumeUnit> oneLitre = new Quantity<>(1.0, VolumeUnit.LITRE);
        Quantity<VolumeUnit> thousandMillilitres = new Quantity<>(1000.0, VolumeUnit.MILLILITRE);
        Quantity<VolumeUnit> oneGallon = new Quantity<>(1.0, VolumeUnit.GALLON);
        demonstrateEquality(oneLitre, thousandMillilitres);
        demonstrateConversion(oneGallon, VolumeUnit.LITRE);
        demonstrateAddition(oneLitre, thousandMillilitres);
        demonstrateAddition(oneLitre, oneGallon, VolumeUnit.MILLILITRE);

        System.out.println("--- Different categories ---");
        System.out.println("1 foot equals 1 kilogram: " + oneFoot.equals((Object) oneKilogram));
    }
}
