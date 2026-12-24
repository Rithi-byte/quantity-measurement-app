package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.model.OperationType;
import com.app.quantitymeasurement.model.QuantityDTO;
import com.app.quantitymeasurement.model.QuantityMeasurementDTO;
import java.util.List;

public interface IQuantityMeasurementService {

    /** Compares two quantities. The resultString is "true" or "false". */
    QuantityMeasurementDTO compare(QuantityDTO first, QuantityDTO second);

    /** Converts the first quantity to the unit of the second. The second value is not used. */
    QuantityMeasurementDTO convert(QuantityDTO quantity, QuantityDTO target);

    /** Adds two quantities. Without a target unit (null), the answer is in the first quantity's unit. */
    QuantityMeasurementDTO add(QuantityDTO first, QuantityDTO second, String targetUnit);

    /** Subtracts the second quantity from the first. The target unit works as in add. */
    QuantityMeasurementDTO subtract(QuantityDTO first, QuantityDTO second, String targetUnit);

    /** Divides the first quantity by the second. The answer is a plain number without a unit. */
    QuantityMeasurementDTO divide(QuantityDTO first, QuantityDTO second);

    List<QuantityMeasurementDTO> getHistoryByOperation(OperationType operation);

    List<QuantityMeasurementDTO> getHistoryByMeasurementType(String measurementType);

    List<QuantityMeasurementDTO> getErrorHistory();

    /** Counts the operations of this kind that worked. */
    long getOperationCount(OperationType operation);
}
