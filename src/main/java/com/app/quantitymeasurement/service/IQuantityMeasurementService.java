package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.entity.QuantityDTO;

public interface IQuantityMeasurementService {

    /** Returns true if both quantities are the same amount. */
    boolean compare(QuantityDTO first, QuantityDTO second);

    /** Converts the first quantity to the unit of the second. The second value is not used. */
    QuantityDTO convert(QuantityDTO quantity, QuantityDTO target);

    /** Adds two quantities. The answer is in the first quantity's unit. */
    QuantityDTO add(QuantityDTO first, QuantityDTO second);

    /** Adds two quantities. The answer is in the target unit, for example "INCHES". */
    QuantityDTO add(QuantityDTO first, QuantityDTO second, String targetUnit);

    /** Subtracts the second quantity from the first. The answer is in the first quantity's unit. */
    QuantityDTO subtract(QuantityDTO first, QuantityDTO second);

    /** Subtracts the second quantity from the first. The answer is in the target unit. */
    QuantityDTO subtract(QuantityDTO first, QuantityDTO second, String targetUnit);

    /** Divides the first quantity by the second. The answer is a plain number. */
    double divide(QuantityDTO first, QuantityDTO second);
}
