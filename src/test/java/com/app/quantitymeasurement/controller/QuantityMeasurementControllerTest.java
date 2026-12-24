package com.app.quantitymeasurement.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.app.quantitymeasurement.entity.QuantityDTO;
import com.app.quantitymeasurement.entity.QuantityDTO.LengthUnit;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.service.IQuantityMeasurementService;
import org.junit.jupiter.api.Test;

// The service is a mock, so only the controller is tested here.
class QuantityMeasurementControllerTest {

    private final QuantityDTO foot = new QuantityDTO(1.0, LengthUnit.FEET);
    private final QuantityDTO inches = new QuantityDTO(12.0, LengthUnit.INCHES);
    private final QuantityDTO answer = new QuantityDTO(99.0, LengthUnit.YARDS);

    private final IQuantityMeasurementService service = mock(IQuantityMeasurementService.class);
    private final QuantityMeasurementController controller = new QuantityMeasurementController(service);

    @Test
    void testController_Comparison() {
        when(service.compare(foot, inches)).thenReturn(true);
        assertTrue(controller.performComparison(foot, inches));
    }

    @Test
    void testController_Conversion() {
        when(service.convert(foot, inches)).thenReturn(answer);
        assertSame(answer, controller.performConversion(foot, inches));
    }

    @Test
    void testController_Addition() {
        when(service.add(foot, inches)).thenReturn(answer);
        when(service.add(foot, inches, "FEET")).thenReturn(foot);
        assertSame(answer, controller.performAddition(foot, inches));
        assertSame(foot, controller.performAddition(foot, inches, "FEET"));
    }

    @Test
    void testController_Subtraction() {
        when(service.subtract(foot, inches)).thenReturn(answer);
        when(service.subtract(foot, inches, "FEET")).thenReturn(foot);
        assertSame(answer, controller.performSubtraction(foot, inches));
        assertSame(foot, controller.performSubtraction(foot, inches, "FEET"));
    }

    @Test
    void testController_Division() {
        when(service.divide(foot, inches)).thenReturn(4.0);
        assertEquals(4.0, controller.performDivision(foot, inches));
    }

    @Test
    void testController_ErrorReachesCaller() {
        when(service.add(foot, inches)).thenThrow(new QuantityMeasurementException("failed"));
        assertThrows(QuantityMeasurementException.class, () -> controller.performAddition(foot, inches));
    }
}
