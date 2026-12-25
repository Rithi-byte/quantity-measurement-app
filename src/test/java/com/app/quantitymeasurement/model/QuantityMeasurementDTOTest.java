package com.app.quantitymeasurement.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class QuantityMeasurementDTOTest {

    private static QuantityMeasurementEntity record(String operation) {
        return new QuantityMeasurementEntity(null, 1.0, "FEET", "LengthUnit", 12.0, "INCHES", "LengthUnit",
                operation, "text", 2.0, "YARDS", "LengthUnit", "message", true, null, null, null);
    }

    @Test
    void testFromEntity_CopiesEveryField() {
        QuantityMeasurementDTO expected = new QuantityMeasurementDTO(1.0, "FEET", "LengthUnit",
                12.0, "INCHES", "LengthUnit", "add", "text", 2.0, "YARDS", "LengthUnit", "message", true);
        assertEquals(expected, QuantityMeasurementDTO.fromEntity(record("ADD")));
    }

    @Test
    void testToEntity_GivesTheSameRecordBack() {
        assertEquals(record("ADD"), QuantityMeasurementDTO.fromEntity(record("ADD")).toEntity());
    }

    @Test
    void testLists() {
        List<QuantityMeasurementEntity> records = List.of(record("ADD"), record("DIVIDE"));
        assertEquals(records, QuantityMeasurementDTO.toEntityList(QuantityMeasurementDTO.fromEntityList(records)));
    }
}
