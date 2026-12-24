package com.app.quantitymeasurement.repository;

import com.app.quantitymeasurement.entity.QuantityMeasurementEntity;
import java.util.List;

// The service only knows this interface, so the storage can be a file or a database.
public interface IQuantityMeasurementRepository {

    void save(QuantityMeasurementEntity entity);

    List<QuantityMeasurementEntity> getAllMeasurements();

    /** Finds measurements by operation, for example "ADD". */
    List<QuantityMeasurementEntity> getMeasurementsByOperation(String operation);

    /** Finds measurements by the type of the first quantity, for example "LengthUnit". */
    List<QuantityMeasurementEntity> getMeasurementsByType(String measurementType);

    int getTotalCount();

    void deleteAll();

    // only a repository with a connection pool has something to report or to close
    default String getPoolStatistics() {
        return "no connection pool";
    }

    default void releaseResources() {
    }
}
