package com.app.quantitymeasurement.repository;

import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

// Spring writes the code for these methods from their names. save, findAll, count and more come from JpaRepository.
@Repository
public interface QuantityMeasurementRepository extends JpaRepository<QuantityMeasurementEntity, Long> {

    List<QuantityMeasurementEntity> findByCreatedByAndOperation(String createdBy, String operation);

    List<QuantityMeasurementEntity> findByCreatedByAndThisMeasurementType(String createdBy, String measurementType);

    List<QuantityMeasurementEntity> findByCreatedAtAfter(LocalDateTime date);

    @Query("SELECT e FROM QuantityMeasurementEntity e WHERE e.operation = :operation AND e.isError = false")
    List<QuantityMeasurementEntity> findSuccessfulByOperation(@Param("operation") String operation);

    long countByCreatedByAndOperationAndIsErrorFalse(String createdBy, String operation);

    List<QuantityMeasurementEntity> findByCreatedByAndIsErrorTrue(String createdBy);
}
