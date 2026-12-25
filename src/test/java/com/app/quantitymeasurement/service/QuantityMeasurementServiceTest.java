package com.app.quantitymeasurement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.model.OperationType;
import com.app.quantitymeasurement.model.QuantityDTO;
import com.app.quantitymeasurement.model.QuantityDTO.LengthUnit;
import com.app.quantitymeasurement.model.QuantityDTO.TemperatureUnit;
import com.app.quantitymeasurement.model.QuantityDTO.VolumeUnit;
import com.app.quantitymeasurement.model.QuantityDTO.WeightUnit;
import com.app.quantitymeasurement.model.QuantityMeasurementDTO;
import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import com.app.quantitymeasurement.repository.QuantityMeasurementRepository;
import com.app.quantitymeasurement.unit.IMeasurable;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;

// The repository is a mock, so only the service is tested here.
class QuantityMeasurementServiceTest {

    private static final String USER = "asha@example.com";

    private final QuantityDTO oneFoot = new QuantityDTO(1.0, LengthUnit.FEET);
    private final QuantityDTO twelveInches = new QuantityDTO(12.0, LengthUnit.INCHES);
    private final QuantityDTO oneKilogram = new QuantityDTO(1.0, WeightUnit.KILOGRAM);
    private final QuantityDTO hundredCelsius = new QuantityDTO(100.0, TemperatureUnit.CELSIUS);

    private final QuantityMeasurementRepository repository = mock(QuantityMeasurementRepository.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final IQuantityMeasurementService service = new QuantityMeasurementServiceImpl(repository, currentUser);

    @BeforeEach
    void saveReturnsTheSameRecord() {
        when(currentUser.email()).thenReturn(USER);
        when(repository.save(any(QuantityMeasurementEntity.class))).thenAnswer(call -> call.getArgument(0));
    }

    private QuantityMeasurementEntity lastSaved() {
        ArgumentCaptor<QuantityMeasurementEntity> captor = ArgumentCaptor.forClass(QuantityMeasurementEntity.class);
        verify(repository, atLeastOnce()).save(captor.capture());
        return captor.getValue();
    }

    private static void assertResult(double value, String unit, String type, QuantityMeasurementDTO actual) {
        assertEquals(value, actual.getResultValue(), 0.01);
        assertEquals(unit, actual.getResultUnit());
        assertEquals(type, actual.getResultMeasurementType());
        assertFalse(actual.isError());
    }

    // checks the exception, and that the failure was saved
    private void assertFails(String operation, String message, Executable call) {
        QuantityMeasurementException error = assertThrows(QuantityMeasurementException.class, call);
        assertEquals(operation + " Error: " + message, error.getMessage());
        assertTrue(lastSaved().isError());
        assertEquals(message, lastSaved().getErrorMessage());
    }

    @Test
    void testService_Compare() {
        assertEquals("true", service.compare(oneFoot, twelveInches).getResultString());
        assertEquals("false", service.compare(oneFoot, new QuantityDTO(2.0, LengthUnit.FEET)).getResultString());
        assertEquals("true", service.compare(
                hundredCelsius, new QuantityDTO(212.0, TemperatureUnit.FAHRENHEIT)).getResultString());
    }

    @Test
    void testService_Compare_CrossCategory() {
        assertFails("compare", "Cannot compare different measurement categories: LengthUnit and WeightUnit",
                () -> service.compare(oneFoot, oneKilogram));
    }

    @Test
    void testService_Convert() {
        assertResult(12.0, "INCHES", "LengthUnit", service.convert(oneFoot, new QuantityDTO(0.0, LengthUnit.INCHES)));
        assertResult(212.0, "FAHRENHEIT", "TemperatureUnit",
                service.convert(hundredCelsius, new QuantityDTO(0.0, TemperatureUnit.FAHRENHEIT)));
    }

    @Test
    void testService_Convert_CrossCategory() {
        assertFails("convert", "Cannot convert between different measurement categories: LengthUnit and WeightUnit",
                () -> service.convert(oneFoot, oneKilogram));
    }

    @Test
    void testService_Add() {
        assertResult(2.0, "FEET", "LengthUnit", service.add(oneFoot, twelveInches, null));
        assertResult(24.0, "INCHES", "LengthUnit", service.add(oneFoot, twelveInches, "INCHES"));
    }

    @Test
    void testService_Add_CrossCategory() {
        assertFails("add",
                "Cannot perform arithmetic between different measurement categories: LengthUnit and WeightUnit",
                () -> service.add(oneFoot, oneKilogram, null));
    }

    @Test
    void testService_Add_Temperature() {
        assertFails("add",
                "Temperature does not support ADD, because arithmetic on absolute temperatures has no meaning",
                () -> service.add(hundredCelsius, hundredCelsius, null));
    }

    @Test
    void testService_Add_InvalidTargetUnit() {
        assertFails("add", "Unit must be valid for the specified measurement type",
                () -> service.add(oneFoot, twelveInches, "GRAM"));
    }

    @Test
    void testService_Subtract() {
        QuantityDTO litres = new QuantityDTO(5.0, VolumeUnit.LITRE);
        QuantityDTO millilitres = new QuantityDTO(500.0, VolumeUnit.MILLILITRE);
        assertResult(4.5, "LITRE", "VolumeUnit", service.subtract(litres, millilitres, null));
        assertResult(4500.0, "MILLILITRE", "VolumeUnit", service.subtract(litres, millilitres, "MILLILITRE"));
    }

    @Test
    void testService_Divide() {
        assertResult(2.0, null, null, service.divide(new QuantityDTO(2.0, LengthUnit.FEET), twelveInches));
    }

    @Test
    void testService_Divide_ByZero() {
        ArithmeticException error = assertThrows(ArithmeticException.class,
                () -> service.divide(oneFoot, new QuantityDTO(0.0, LengthUnit.INCHES)));
        assertEquals("Divide by zero", error.getMessage());
        assertTrue(lastSaved().isError());
        assertEquals("Divide by zero", lastSaved().getErrorMessage());
    }

    @Test
    void testService_SavesInputsAndAnswer() {
        service.add(oneFoot, twelveInches, null);
        QuantityMeasurementEntity saved = lastSaved();
        assertEquals("ADD", saved.getOperation());
        assertEquals(1.0, saved.getThisValue());
        assertEquals("FEET", saved.getThisUnit());
        assertEquals(12.0, saved.getThatValue());
        assertEquals("INCHES", saved.getThatUnit());
        assertEquals(2.0, saved.getResultValue());
        assertNull(saved.getErrorMessage());
    }

    @Test
    void testService_History() {
        QuantityMeasurementEntity record = new QuantityMeasurementEntity();
        record.setOperation("ADD");
        when(repository.findByCreatedByAndOperation(USER, "ADD")).thenReturn(List.of(record));
        when(repository.findByCreatedByAndThisMeasurementType(USER, "LengthUnit")).thenReturn(List.of(record, record));
        when(repository.findByCreatedByAndIsErrorTrue(USER)).thenReturn(List.of());
        when(repository.countByCreatedByAndOperationAndIsErrorFalse(USER, "ADD")).thenReturn(7L);

        assertEquals("add", service.getHistoryByOperation(OperationType.ADD).get(0).getOperation());
        assertEquals(2, service.getHistoryByMeasurementType("LengthUnit").size());
        assertEquals(0, service.getErrorHistory().size());
        assertEquals(7, service.getOperationCount(OperationType.ADD));
    }

    @Test
    void testUnitNames_MatchBetweenDtoAndService() {
        QuantityDTO.IMeasurableUnit[][] categories = {
            LengthUnit.values(), WeightUnit.values(), VolumeUnit.values(), TemperatureUnit.values()
        };
        for (QuantityDTO.IMeasurableUnit[] units : categories) {
            for (QuantityDTO.IMeasurableUnit unit : units) {
                IMeasurable found = IMeasurable.fromName(unit.getMeasurementType(), unit.getUnitName());
                assertEquals(unit.getUnitName(), found.getUnitName());
            }
        }
    }

    @Test
    void testService_SavesWhoDidIt() {
        service.compare(oneFoot, twelveInches);
        assertEquals(USER, lastSaved().getCreatedBy());
    }
}
