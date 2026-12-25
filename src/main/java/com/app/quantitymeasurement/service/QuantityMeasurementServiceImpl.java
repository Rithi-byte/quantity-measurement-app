package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.model.OperationType;
import com.app.quantitymeasurement.model.QuantityDTO;
import com.app.quantitymeasurement.model.QuantityMeasurementDTO;
import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import com.app.quantitymeasurement.model.QuantityModel;
import com.app.quantitymeasurement.quantity.Quantity;
import com.app.quantitymeasurement.repository.QuantityMeasurementRepository;
import com.app.quantitymeasurement.unit.IMeasurable;
import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// The business logic. Every operation is saved, including the ones that fail. People see only their own history.
// There is no @Transactional, because it would undo the saved error when the exception is thrown.
@Service
public class QuantityMeasurementServiceImpl implements IQuantityMeasurementService {

    private static final Logger logger = LoggerFactory.getLogger(QuantityMeasurementServiceImpl.class);

    private final QuantityMeasurementRepository repository;
    private final CurrentUser currentUser;

    public QuantityMeasurementServiceImpl(QuantityMeasurementRepository repository, CurrentUser currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }

    @Override
    public QuantityMeasurementDTO compare(QuantityDTO first, QuantityDTO second) {
        return execute(OperationType.COMPARE, first, second, record -> {
            Quantity<IMeasurable> left = toQuantity(first);
            Quantity<IMeasurable> right = toQuantity(second);
            requireSameCategory(left, right, "Cannot compare");
            record.setResultString(String.valueOf(left.equals(right)));
        });
    }

    @Override
    public QuantityMeasurementDTO convert(QuantityDTO quantity, QuantityDTO target) {
        return execute(OperationType.CONVERT, quantity, target, record -> {
            Quantity<IMeasurable> source = toQuantity(quantity);
            Quantity<IMeasurable> wanted = toQuantity(target);
            requireSameCategory(source, wanted, "Cannot convert between");
            setResult(record, source.convertTo(wanted.getUnit()));
        });
    }

    @Override
    public QuantityMeasurementDTO add(QuantityDTO first, QuantityDTO second, String targetUnit) {
        return execute(OperationType.ADD, first, second, record -> {
            Quantity<IMeasurable> left = toQuantity(first);
            Quantity<IMeasurable> right = toQuantity(second);
            requireSameCategory(left, right, "Cannot perform arithmetic between");
            setResult(record, left.add(right, findTarget(first, targetUnit)));
        });
    }

    @Override
    public QuantityMeasurementDTO subtract(QuantityDTO first, QuantityDTO second, String targetUnit) {
        return execute(OperationType.SUBTRACT, first, second, record -> {
            Quantity<IMeasurable> left = toQuantity(first);
            Quantity<IMeasurable> right = toQuantity(second);
            requireSameCategory(left, right, "Cannot perform arithmetic between");
            setResult(record, left.subtract(right, findTarget(first, targetUnit)));
        });
    }

    @Override
    public QuantityMeasurementDTO divide(QuantityDTO first, QuantityDTO second) {
        return execute(OperationType.DIVIDE, first, second, record -> {
            Quantity<IMeasurable> left = toQuantity(first);
            Quantity<IMeasurable> right = toQuantity(second);
            requireSameCategory(left, right, "Cannot perform arithmetic between");
            record.setResultValue(left.divide(right));
        });
    }

    @Override
    public List<QuantityMeasurementDTO> getHistoryByOperation(OperationType operation) {
        return QuantityMeasurementDTO.fromEntityList(
                repository.findByCreatedByAndOperation(currentUser.email(), operation.name()));
    }

    @Override
    public List<QuantityMeasurementDTO> getHistoryByMeasurementType(String measurementType) {
        return QuantityMeasurementDTO.fromEntityList(
                repository.findByCreatedByAndThisMeasurementType(currentUser.email(), measurementType));
    }

    @Override
    public List<QuantityMeasurementDTO> getErrorHistory() {
        return QuantityMeasurementDTO.fromEntityList(repository.findByCreatedByAndIsErrorTrue(currentUser.email()));
    }

    @Override
    public long getOperationCount(OperationType operation) {
        return repository.countByCreatedByAndOperationAndIsErrorFalse(currentUser.email(), operation.name());
    }

    // fills in the inputs, lets the calculation fill in the answer, and saves the record
    private QuantityMeasurementDTO execute(OperationType operation, QuantityDTO first, QuantityDTO second,
            Consumer<QuantityMeasurementEntity> calculation) {
        QuantityMeasurementEntity record = newRecord(operation, first, second);
        try {
            calculation.accept(record);
        } catch (ArithmeticException e) {
            saveError(record, e);
            throw e;
        } catch (IllegalArgumentException | UnsupportedOperationException e) {
            saveError(record, e);
            throw new QuantityMeasurementException(operation.label() + " Error: " + e.getMessage(), e);
        }
        return QuantityMeasurementDTO.fromEntity(repository.save(record));
    }

    private void saveError(QuantityMeasurementEntity record, RuntimeException problem) {
        logger.warn("{} failed: {}", record.getOperation(), problem.getMessage());
        record.setError(true);
        record.setErrorMessage(problem.getMessage());
        repository.save(record);
    }

    private QuantityMeasurementEntity newRecord(
            OperationType operation, QuantityDTO first, QuantityDTO second) {
        QuantityMeasurementEntity record = new QuantityMeasurementEntity();
        record.setOperation(operation.name());
        record.setCreatedBy(currentUser.email());
        record.setThisValue(first.getValue());
        record.setThisUnit(first.getUnit());
        record.setThisMeasurementType(first.getMeasurementType());
        record.setThatValue(second.getValue());
        record.setThatUnit(second.getUnit());
        record.setThatMeasurementType(second.getMeasurementType());
        return record;
    }

    private static void setResult(QuantityMeasurementEntity record, Quantity<IMeasurable> result) {
        record.setResultValue(result.getValue());
        record.setResultUnit(result.getUnit().getUnitName());
        record.setResultMeasurementType(result.getUnit().getMeasurementType());
    }

    // without a target unit, the answer is in the first quantity's unit
    private static IMeasurable findTarget(QuantityDTO first, String targetUnit) {
        return IMeasurable.fromName(
                first.getMeasurementType(), targetUnit == null ? first.getUnit() : targetUnit);
    }

    private static void requireSameCategory(
            Quantity<IMeasurable> first, Quantity<IMeasurable> second, String problem) {
        String firstType = first.getUnit().getMeasurementType();
        String secondType = second.getUnit().getMeasurementType();
        if (!firstType.equals(secondType)) {
            throw new IllegalArgumentException(
                    problem + " different measurement categories: " + firstType + " and " + secondType);
        }
    }

    // finds the real unit for the names in the DTO
    private static QuantityModel<IMeasurable> convertDtoToModel(QuantityDTO dto) {
        return new QuantityModel<>(dto.getValue(), IMeasurable.fromName(dto.getMeasurementType(), dto.getUnit()));
    }

    // Quantity from the earlier use cases still does the calculating
    private static Quantity<IMeasurable> toQuantity(QuantityDTO dto) {
        QuantityModel<IMeasurable> model = convertDtoToModel(dto);
        return new Quantity<>(model.getValue(), model.getUnit());
    }
}
