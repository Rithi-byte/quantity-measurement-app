package com.bridgelabz;

public class QuantityMeasurementApp {

    // Holds one measurement in feet. The value cannot change after creation.
    public static class Feet {
        private final double value;

        public Feet(double value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            // same object in memory
            if (this == obj) {
                return true;
            }
            // null or a different type can never be equal
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            Feet other = (Feet) obj;
            // Double.compare is safer than == for decimal values
            return Double.compare(value, other.value) == 0;
        }

        @Override
        public int hashCode() {
            return Double.hashCode(value);
        }
    }

    // Holds one measurement in inches. The value cannot change after creation.
    public static class Inches {
        private final double value;

        public Inches(double value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            // same object in memory
            if (this == obj) {
                return true;
            }
            // null or a different type can never be equal
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            Inches other = (Inches) obj;
            // Double.compare is safer than == for decimal values
            return Double.compare(value, other.value) == 0;
        }

        @Override
        public int hashCode() {
            return Double.hashCode(value);
        }
    }

    // checks two values that are both in feet
    public static boolean areFeetEqual(double first, double second) {
        return new Feet(first).equals(new Feet(second));
    }

    // checks two values that are both in inches
    public static boolean areInchesEqual(double first, double second) {
        return new Inches(first).equals(new Inches(second));
    }

    public static void main(String[] args) {
        System.out.println("Input: 1.0 inch and 1.0 inch");
        System.out.println("Output: Equal (" + areInchesEqual(1.0, 1.0) + ")");

        System.out.println("Input: 1.0 ft and 1.0 ft");
        System.out.println("Output: Equal (" + areFeetEqual(1.0, 1.0) + ")");
    }
}
