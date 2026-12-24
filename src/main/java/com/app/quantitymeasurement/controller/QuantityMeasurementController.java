package com.app.quantitymeasurement.controller;

import com.app.quantitymeasurement.entity.QuantityDTO;
import com.app.quantitymeasurement.service.IQuantityMeasurementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Takes requests, passes them to the service and logs the answers. No calculation happens here.
public class QuantityMeasurementController {

    private static final Logger logger = LoggerFactory.getLogger(QuantityMeasurementController.class);

    private final IQuantityMeasurementService service;

    public QuantityMeasurementController(IQuantityMeasurementService service) {
        this.service = service;
    }

    public boolean performComparison(QuantityDTO first, QuantityDTO second) {
        logger.info("Input: {} and {}", first, second);
        boolean equal = service.compare(first, second);
        logger.info("Output: Equal ({})", equal);
        return equal;
    }

    // the target only says which unit is wanted, its value is not used
    public QuantityDTO performConversion(QuantityDTO quantity, QuantityDTO target) {
        logger.info("Input: convert({}, {})", quantity, target.getUnit());
        return show(service.convert(quantity, target));
    }

    public QuantityDTO performAddition(QuantityDTO first, QuantityDTO second) {
        logger.info("Input: add({}, {})", first, second);
        return show(service.add(first, second));
    }

    public QuantityDTO performAddition(QuantityDTO first, QuantityDTO second, String targetUnit) {
        logger.info("Input: add({}, {}, {})", first, second, targetUnit);
        return show(service.add(first, second, targetUnit));
    }

    public QuantityDTO performSubtraction(QuantityDTO first, QuantityDTO second) {
        logger.info("Input: subtract({}, {})", first, second);
        return show(service.subtract(first, second));
    }

    public QuantityDTO performSubtraction(QuantityDTO first, QuantityDTO second, String targetUnit) {
        logger.info("Input: subtract({}, {}, {})", first, second, targetUnit);
        return show(service.subtract(first, second, targetUnit));
    }

    public double performDivision(QuantityDTO first, QuantityDTO second) {
        logger.info("Input: divide({}, {})", first, second);
        double ratio = service.divide(first, second);
        logger.info("Output: {}", ratio);
        return ratio;
    }

    private static QuantityDTO show(QuantityDTO result) {
        logger.info("Output: {}", result);
        return result;
    }
}
