package com.app.quantitymeasurement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.app.quantitymeasurement.entity.QuantityDTO.LengthUnit;
import com.app.quantitymeasurement.entity.QuantityDTO.TemperatureUnit;
import com.app.quantitymeasurement.entity.QuantityDTO.VolumeUnit;
import com.app.quantitymeasurement.entity.QuantityDTO.WeightUnit;
import com.app.quantitymeasurement.entity.QuantityDTO;
import com.app.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.repository.IQuantityMeasurementRepository;
import com.app.quantitymeasurement.unit.IMeasurable;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;

class QuantityMeasurementServiceTest {

    private final QuantityDTO oneFoot = new QuantityDTO(1.0, LengthUnit.FEET);
    private final QuantityDTO twelveInches = new QuantityDTO(12.0, LengthUnit.INCHES);
    private final QuantityDTO oneKilogram = new QuantityDTO(1.0, WeightUnit.KILOGRAM);
    private final QuantityDTO hundredCelsius = new QuantityDTO(100.0, TemperatureUnit.CELSIUS);

    private final IQuantityMeasurementRepository repository = mock(IQuantityMeasurementRepository.class);
    private final IQuantityMeasurementService service = new QuantityMeasurementServiceImpl(repository);

    // everything the service gave to the repository, in order
    private List<QuantityMeasurementEntity> saved() {
        ArgumentCaptor<QuantityMeasurementEntity> captor = ArgumentCaptor.forClass(QuantityMeasurementEntity.class);
        verify(repository, atLeastOnce()).save(captor.capture());
        return captor.getAllValues();
    }

    private static void assertQuantity(double value, String unit, String type, QuantityDTO actual) {
        assertEquals(value, actual.getValue(), 0.01);
        assertEquals(unit, actual.getUnit());
        assertEquals(type, actual.getMeasurementType());
    }

    // checks the exception and that the failure was saved with the same message
    private void assertFails(String message, Executable call) {
        assertEquals(message, assertThrows(QuantityMeasurementException.class, call).getMessage());
        QuantityMeasurementEntity last = saved().get(saved().size() - 1);
        assertTrue(last.isError());
        assertEquals(message, last.getErrorMessage());
    }

    @Test
    void testService_CompareEquality_SameUnit_Success() {
        assertTrue(service.compare(oneFoot, new QuantityDTO(1.0, LengthUnit.FEET)));
        assertFalse(service.compare(oneFoot, new QuantityDTO(2.0, LengthUnit.FEET)));
    }

    @Test
    void testService_CompareEquality_DifferentUnit_Success() {
        assertTrue(service.compare(oneFoot, twelveInches));
        assertTrue(service.compare(hundredCelsius, new QuantityDTO(212.0, TemperatureUnit.FAHRENHEIT)));
    }

    @Test
    void testService_CompareEquality_CrossCategory_Error() {
        assertFails("compare Error: Cannot compare different measurement categories: LengthUnit and WeightUnit",
                () -> service.compare(oneFoot, oneKilogram));
    }

    @Test
    void testService_Convert_Success() {
        assertQuantity(12.0, "INCHES", "LengthUnit", service.convert(oneFoot, new QuantityDTO(0.0, LengthUnit.INCHES)));
        assertQuantity(212.0, "FAHRENHEIT", "TemperatureUnit",
                service.convert(hundredCelsius, new QuantityDTO(0.0, TemperatureUnit.FAHRENHEIT)));
    }

    @Test
    void testService_Convert_CrossCategory_Error() {
        assertFails("convert Error: Cannot convert between different measurement categories: LengthUnit and WeightUnit",
                () -> service.convert(oneFoot, oneKilogram));
    }

    @Test
    void testService_Add_Success() {
        assertQuantity(2.0, "FEET", "LengthUnit", service.add(oneFoot, twelveInches));
        assertQuantity(24.0, "INCHES", "LengthUnit", service.add(oneFoot, twelveInches, "INCHES"));
    }

    @Test
    void testService_Add_CrossCategory_Error() {
        assertFails("add Error: Cannot perform arithmetic between different measurement categories: LengthUnit and WeightUnit",
                () -> service.add(oneFoot, oneKilogram));
    }

    @Test
    void testService_Add_UnsupportedOperation_Error() {
        assertFails("add Error: Temperature does not support ADD,"
                + " because arithmetic on absolute temperatures has no meaning",
                () -> service.add(hundredCelsius, hundredCelsius));
    }

    @Test
    void testService_Subtract_Success() {
        QuantityDTO litres = new QuantityDTO(5.0, VolumeUnit.LITRE);
        QuantityDTO millilitres = new QuantityDTO(500.0, VolumeUnit.MILLILITRE);
        assertQuantity(4.5, "LITRE", "VolumeUnit", service.subtract(litres, millilitres));
        assertQuantity(4500.0, "MILLILITRE", "VolumeUnit", service.subtract(litres, millilitres, "MILLILITRE"));
    }

    @Test
    void testService_Divide_Success() {
        assertEquals(1.0, service.divide(oneFoot, twelveInches), 1e-9);
    }

    @Test
    void testService_Divide_ByZero_Error() {
        assertFails("divide Error: Divide by zero",
                () -> service.divide(oneFoot, new QuantityDTO(0.0, LengthUnit.FEET)));
    }

    @Test
    void testService_InvalidInput_Error() {
        String invalidUnit = "Error: Unit must be valid for the specified measurement type";
        assertFails("compare " + invalidUnit,
                () -> service.compare(new QuantityDTO(1.0, "FOOT", "LengthUnit"), twelveInches));
        assertFails("add " + invalidUnit, () -> service.add(oneFoot, twelveInches, "GRAM"));
        assertFails("add Error: Quantity cannot be null", () -> service.add(null, twelveInches));
        assertFails("add Error: Value must be a finite number",
                () -> service.add(new QuantityDTO(Double.NaN, LengthUnit.FEET), twelveInches));
    }

    @Test
    void testService_ExceptionKeepsItsCause() {
        QuantityMeasurementException error = assertThrows(QuantityMeasurementException.class,
                () -> service.divide(oneFoot, new QuantityDTO(0.0, LengthUnit.FEET)));
        assertInstanceOf(ArithmeticException.class, error.getCause());
    }

    @Test
    void testService_SavesEveryOperation() {
        service.compare(oneFoot, twelveInches);
        service.convert(oneFoot, twelveInches);
        service.add(oneFoot, twelveInches);
        service.subtract(oneFoot, twelveInches);
        service.divide(oneFoot, twelveInches);

        assertEquals(List.of("COMPARE", "CONVERT", "ADD", "SUBTRACT", "DIVIDE"),
                saved().stream().map(QuantityMeasurementEntity::getOperation).toList());
        assertEquals("true", saved().get(0).getResultString());
        assertEquals("INCHES", saved().get(1).getResultUnit());
        assertEquals(2.0, saved().get(2).getResultValue());
        assertNull(saved().get(4).getResultUnit());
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
}
