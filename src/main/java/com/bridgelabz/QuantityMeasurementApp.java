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

    // the answer is in the first quantity's unit
    public static <U extends IMeasurable> Quantity<U> demonstrateSubtraction(
            Quantity<U> first, Quantity<U> second) {
        return demonstrateSubtraction(first, second, first.getUnit());
    }

    // the answer is in the target unit
    public static <U extends IMeasurable> Quantity<U> demonstrateSubtraction(
            Quantity<U> first, Quantity<U> second, U target) {
        Quantity<U> difference = first.subtract(second, target);
        System.out.println("Input: subtract(" + first + ", " + second + ", " + target.getUnitName() + ")");
        System.out.println("Output: " + difference);
        return difference;
    }

    public static <U extends IMeasurable> double demonstrateDivision(Quantity<U> first, Quantity<U> second) {
        double ratio = first.divide(second);
        System.out.println("Input: divide(" + first + ", " + second + ")");
        System.out.println("Output: " + ratio);
        return ratio;
    }

    public static void main(String[] args) {
        System.out.println("--- Length ---");
        Quantity<LengthUnit> oneFoot = new Quantity<>(1.0, LengthUnit.FEET);
        Quantity<LengthUnit> twelveInches = new Quantity<>(12.0, LengthUnit.INCHES);
        demonstrateEquality(oneFoot, twelveInches);
        demonstrateConversion(oneFoot, LengthUnit.INCHES);
        demonstrateAddition(oneFoot, twelveInches);
        demonstrateSubtraction(new Quantity<>(10.0, LengthUnit.FEET), new Quantity<>(6.0, LengthUnit.INCHES));
        demonstrateDivision(new Quantity<>(24.0, LengthUnit.INCHES), new Quantity<>(2.0, LengthUnit.FEET));

        System.out.println("--- Weight ---");
        Quantity<WeightUnit> oneKilogram = new Quantity<>(1.0, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> thousandGrams = new Quantity<>(1000.0, WeightUnit.GRAM);
        demonstrateEquality(oneKilogram, thousandGrams);
        demonstrateConversion(oneKilogram, WeightUnit.GRAM);
        demonstrateAddition(oneKilogram, thousandGrams, WeightUnit.KILOGRAM);
        demonstrateSubtraction(
                new Quantity<>(10.0, WeightUnit.KILOGRAM), new Quantity<>(5000.0, WeightUnit.GRAM), WeightUnit.GRAM);
        demonstrateDivision(new Quantity<>(10.0, WeightUnit.KILOGRAM), new Quantity<>(5.0, WeightUnit.KILOGRAM));

        System.out.println("--- Volume ---");
        Quantity<VolumeUnit> oneLitre = new Quantity<>(1.0, VolumeUnit.LITRE);
        Quantity<VolumeUnit> thousandMillilitres = new Quantity<>(1000.0, VolumeUnit.MILLILITRE);
        Quantity<VolumeUnit> oneGallon = new Quantity<>(1.0, VolumeUnit.GALLON);
        demonstrateEquality(oneLitre, thousandMillilitres);
        demonstrateConversion(oneGallon, VolumeUnit.LITRE);
        demonstrateAddition(oneLitre, thousandMillilitres);
        demonstrateAddition(oneLitre, oneGallon, VolumeUnit.MILLILITRE);
        demonstrateSubtraction(
                new Quantity<>(5.0, VolumeUnit.LITRE), new Quantity<>(500.0, VolumeUnit.MILLILITRE));
        demonstrateDivision(new Quantity<>(5.0, VolumeUnit.LITRE), new Quantity<>(10.0, VolumeUnit.LITRE));

        System.out.println("--- Temperature ---");
        Quantity<TemperatureUnit> hundredCelsius = new Quantity<>(100.0, TemperatureUnit.CELSIUS);
        demonstrateEquality(hundredCelsius, new Quantity<>(212.0, TemperatureUnit.FAHRENHEIT));
        demonstrateConversion(hundredCelsius, TemperatureUnit.FAHRENHEIT);
        demonstrateConversion(new Quantity<>(0.0, TemperatureUnit.CELSIUS), TemperatureUnit.KELVIN);
        try {
            demonstrateAddition(hundredCelsius, new Quantity<>(50.0, TemperatureUnit.CELSIUS));
        } catch (UnsupportedOperationException e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("--- Different categories ---");
        System.out.println("1 foot equals 1 kilogram: " + oneFoot.equals((Object) oneKilogram));
    }
}
