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

    public static void main(String[] args) {
        Feet first = new Feet(1.0);
        Feet second = new Feet(1.0);

        System.out.println("Input: 1.0 ft and 1.0 ft");
        System.out.println("Output: Equal (" + first.equals(second) + ")");
    }
}
