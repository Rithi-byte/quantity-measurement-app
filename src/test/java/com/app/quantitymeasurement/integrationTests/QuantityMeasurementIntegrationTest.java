package com.app.quantitymeasurement.integrationTests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.QuantityMeasurementApp;
import com.app.quantitymeasurement.controller.QuantityMeasurementController;
import com.app.quantitymeasurement.entity.QuantityDTO.LengthUnit;
import com.app.quantitymeasurement.entity.QuantityDTO.WeightUnit;
import com.app.quantitymeasurement.entity.QuantityDTO;
import com.app.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

// Checks all the layers together, from the controller down to the database.
class QuantityMeasurementIntegrationTest {

    private final QuantityMeasurementApp app = QuantityMeasurementApp.getInstance();
    private final QuantityMeasurementController controller = app.getController();

    private final QuantityDTO tenFeet = new QuantityDTO(10.0, LengthUnit.FEET);
    private final QuantityDTO sixInches = new QuantityDTO(6.0, LengthUnit.INCHES);

    @AfterEach
    void closeApp() {
        app.closeResources();
    }

    @Test
    void testApp_IsSingleton() {
        assertSame(app, QuantityMeasurementApp.getInstance());
    }

    @Test
    void testController_Comparison() {
        assertTrue(controller.performComparison(tenFeet, new QuantityDTO(120.0, LengthUnit.INCHES)));
    }

    @Test
    void testController_Conversion() {
        assertEquals(120.0, controller.performConversion(tenFeet, sixInches).getValue(), 1e-6);
    }

    @Test
    void testController_Addition() {
        assertEquals(10.5, controller.performAddition(tenFeet, sixInches).getValue());
        assertEquals(126.0, controller.performAddition(tenFeet, sixInches, "INCHES").getValue());
    }

    @Test
    void testController_Subtraction() {
        assertEquals(9.5, controller.performSubtraction(tenFeet, sixInches).getValue());
        assertEquals(114.0, controller.performSubtraction(tenFeet, sixInches, "INCHES").getValue());
    }

    @Test
    void testController_Division() {
        assertEquals(20.0, controller.performDivision(tenFeet, sixInches), 1e-9);
    }

    @Test
    void testController_ErrorReachesCaller() {
        assertThrows(QuantityMeasurementException.class,
                () -> controller.performAddition(tenFeet, new QuantityDTO(1.0, WeightUnit.KILOGRAM)));
    }

    @Test
    void testOperations_AreSavedInDatabase() {
        controller.performAddition(tenFeet, sixInches);
        assertThrows(QuantityMeasurementException.class,
                () -> controller.performAddition(tenFeet, new QuantityDTO(1.0, WeightUnit.KILOGRAM)));

        List<QuantityMeasurementEntity> saved = app.getRepository().getMeasurementsByOperation("ADD");
        assertEquals(2, saved.size());
        assertEquals(10.5, saved.get(0).getResultValue());
        assertTrue(saved.get(1).isError());
    }

    @Test
    void testDeleteAllMeasurements() {
        controller.performAddition(tenFeet, sixInches);
        app.deleteAllMeasurements();
        assertEquals(0, app.getRepository().getTotalCount());
    }

    @Test
    void testMain_RunsWithoutError() {
        QuantityMeasurementApp.main(new String[0]);
    }
}
