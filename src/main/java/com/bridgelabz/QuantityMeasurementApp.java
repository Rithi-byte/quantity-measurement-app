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

    public static void main(String[] args) {
        demonstrateLengthEquality(
                new QuantityLength(1.0, LengthUnit.YARDS), new QuantityLength(3.0, LengthUnit.FEET));
        demonstrateLengthEquality(
                new QuantityLength(1.0, LengthUnit.YARDS), new QuantityLength(36.0, LengthUnit.INCHES));
        demonstrateLengthEquality(
                new QuantityLength(2.0, LengthUnit.YARDS), new QuantityLength(2.0, LengthUnit.YARDS));
        demonstrateLengthEquality(
                new QuantityLength(2.0, LengthUnit.CENTIMETERS), new QuantityLength(2.0, LengthUnit.CENTIMETERS));
        demonstrateLengthEquality(
                new QuantityLength(1.0, LengthUnit.CENTIMETERS), new QuantityLength(0.393701, LengthUnit.INCHES));
    }
}
