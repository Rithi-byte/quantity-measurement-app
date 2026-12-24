package com.bridgelabz;

// Takes requests, passes them to the service and prints the answers. No calculation happens here.
public class QuantityMeasurementController {

    private final IQuantityMeasurementService service;

    public QuantityMeasurementController(IQuantityMeasurementService service) {
        this.service = service;
    }

    public boolean performComparison(QuantityDTO first, QuantityDTO second) {
        System.out.println("Input: " + first + " and " + second);
        boolean equal = service.compare(first, second);
        System.out.println("Output: Equal (" + equal + ")");
        return equal;
    }

    // the target only says which unit is wanted, its value is not used
    public QuantityDTO performConversion(QuantityDTO quantity, QuantityDTO target) {
        System.out.println("Input: convert(" + quantity + ", " + target.getUnit() + ")");
        return show(service.convert(quantity, target));
    }

    public QuantityDTO performAddition(QuantityDTO first, QuantityDTO second) {
        System.out.println("Input: add(" + first + ", " + second + ")");
        return show(service.add(first, second));
    }

    public QuantityDTO performAddition(QuantityDTO first, QuantityDTO second, String targetUnit) {
        System.out.println("Input: add(" + first + ", " + second + ", " + targetUnit + ")");
        return show(service.add(first, second, targetUnit));
    }

    public QuantityDTO performSubtraction(QuantityDTO first, QuantityDTO second) {
        System.out.println("Input: subtract(" + first + ", " + second + ")");
        return show(service.subtract(first, second));
    }

    public QuantityDTO performSubtraction(QuantityDTO first, QuantityDTO second, String targetUnit) {
        System.out.println("Input: subtract(" + first + ", " + second + ", " + targetUnit + ")");
        return show(service.subtract(first, second, targetUnit));
    }

    public double performDivision(QuantityDTO first, QuantityDTO second) {
        System.out.println("Input: divide(" + first + ", " + second + ")");
        double ratio = service.divide(first, second);
        System.out.println("Output: " + ratio);
        return ratio;
    }

    private static QuantityDTO show(QuantityDTO result) {
        System.out.println("Output: " + result);
        return result;
    }
}
