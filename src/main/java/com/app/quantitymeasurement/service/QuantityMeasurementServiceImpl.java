package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.entity.QuantityDTO;
import com.app.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.app.quantitymeasurement.entity.QuantityModel;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.quantity.Quantity;
import com.app.quantitymeasurement.repository.IQuantityMeasurementRepository;
import com.app.quantitymeasurement.unit.IMeasurable;
import java.util.function.Function;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// The business logic. Every operation is saved in the repository, including the ones that fail.
public class QuantityMeasurementServiceImpl implements IQuantityMeasurementService {

    private static final Logger logger = LoggerFactory.getLogger(QuantityMeasurementServiceImpl.class);

    private final IQuantityMeasurementRepository repository;

    public QuantityMeasurementServiceImpl(IQuantityMeasurementRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean compare(QuantityDTO first, QuantityDTO second) {
        return execute("COMPARE", first, second, () -> {
            Quantity<IMeasurable> left = toQuantity(first);
            Quantity<IMeasurable> right = toQuantity(second);
            requireSameCategory(left, right, "Cannot compare");
            return left.equals(right);
        }, equal -> new QuantityMeasurementEntity(first, second, "COMPARE", equal.booleanValue()));
    }

    @Override
    public QuantityDTO convert(QuantityDTO quantity, QuantityDTO target) {
        return execute("CONVERT", quantity, target, () -> {
            Quantity<IMeasurable> source = toQuantity(quantity);
            Quantity<IMeasurable> wanted = toQuantity(target);
            requireSameCategory(source, wanted, "Cannot convert between");
            return toDto(source.convertTo(wanted.getUnit()));
        }, result -> new QuantityMeasurementEntity(quantity, target, "CONVERT", result));
    }

    @Override
    public QuantityDTO add(QuantityDTO first, QuantityDTO second) {
        return add(first, second, null);
    }

    @Override
    public QuantityDTO add(QuantityDTO first, QuantityDTO second, String targetUnit) {
        return execute("ADD", first, second, () -> {
            Quantity<IMeasurable> left = toQuantity(first);
            Quantity<IMeasurable> right = toQuantity(second);
            requireSameCategory(left, right, "Cannot perform arithmetic between");
            return toDto(left.add(right, findTarget(first, targetUnit)));
        }, result -> new QuantityMeasurementEntity(first, second, "ADD", result));
    }

    @Override
    public QuantityDTO subtract(QuantityDTO first, QuantityDTO second) {
        return subtract(first, second, null);
    }

    @Override
    public QuantityDTO subtract(QuantityDTO first, QuantityDTO second, String targetUnit) {
        return execute("SUBTRACT", first, second, () -> {
            Quantity<IMeasurable> left = toQuantity(first);
            Quantity<IMeasurable> right = toQuantity(second);
            requireSameCategory(left, right, "Cannot perform arithmetic between");
            return toDto(left.subtract(right, findTarget(first, targetUnit)));
        }, result -> new QuantityMeasurementEntity(first, second, "SUBTRACT", result));
    }

    @Override
    public double divide(QuantityDTO first, QuantityDTO second) {
        return execute("DIVIDE", first, second, () -> {
            Quantity<IMeasurable> left = toQuantity(first);
            Quantity<IMeasurable> right = toQuantity(second);
            requireSameCategory(left, right, "Cannot perform arithmetic between");
            return left.divide(right);
        }, ratio -> new QuantityMeasurementEntity(first, second, "DIVIDE", ratio.doubleValue()));
    }

    // runs the calculation, then saves the answer or the error
    private <R> R execute(String operation, QuantityDTO first, QuantityDTO second,
            Supplier<R> calculation, Function<R, QuantityMeasurementEntity> toEntity) {
        R result;
        try {
            result = calculation.get();
        } catch (IllegalArgumentException | ArithmeticException | UnsupportedOperationException e) {
            String message = operation.toLowerCase() + " Error: " + e.getMessage();
            logger.warn("Operation failed: {}", message);
            repository.save(new QuantityMeasurementEntity(first, second, operation, message));
            throw new QuantityMeasurementException(message, e);
        }
        repository.save(toEntity.apply(result));
        return result;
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
    private static QuantityModel<IMeasurable> toModel(QuantityDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Quantity cannot be null");
        }
        return new QuantityModel<>(dto.getValue(), IMeasurable.fromName(dto.getMeasurementType(), dto.getUnit()));
    }

    // Quantity from the earlier use cases still does the calculating
    private static Quantity<IMeasurable> toQuantity(QuantityDTO dto) {
        QuantityModel<IMeasurable> model = toModel(dto);
        return new Quantity<>(model.getValue(), model.getUnit());
    }

    private static QuantityDTO toDto(Quantity<IMeasurable> quantity) {
        return new QuantityDTO(quantity.getValue(),
                quantity.getUnit().getUnitName(), quantity.getUnit().getMeasurementType());
    }
}
