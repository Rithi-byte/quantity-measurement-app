package com.bridgelabz;

import java.util.List;

// The service only knows this interface, so the storage can be changed later.
public interface IQuantityMeasurementRepository {

    void save(QuantityMeasurementEntity entity);

    List<QuantityMeasurementEntity> getAllMeasurements();
}
