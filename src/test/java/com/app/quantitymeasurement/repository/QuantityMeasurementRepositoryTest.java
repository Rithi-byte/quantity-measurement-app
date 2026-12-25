package com.app.quantitymeasurement.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;

// Starts only the database layer. Every test is rolled back, so each one begins with an empty table.
@DataJpaTest
class QuantityMeasurementRepositoryTest {

    private static final String USER = "asha@example.com";

    @Autowired
    private QuantityMeasurementRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    private QuantityMeasurementEntity save(String operation, String type, boolean error) {
        QuantityMeasurementEntity record = new QuantityMeasurementEntity();
        record.setOperation(operation);
        record.setThisUnit("X");
        record.setThisMeasurementType(type);
        record.setThatUnit("X");
        record.setThatMeasurementType(type);
        record.setError(error);
        record.setCreatedBy(USER);
        return repository.saveAndFlush(record);
    }

    @Test
    void testSave_FillsIdAndTimes() {
        QuantityMeasurementEntity saved = save("ADD", "LengthUnit", false);
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals(saved.getCreatedAt(), saved.getUpdatedAt());
    }

    @Test
    void testH2DatabasePersistence() {
        save("ADD", "LengthUnit", false);
        assertEquals("ADD", jdbc.queryForObject("SELECT operation FROM quantity_measurement_entity", String.class));
    }

    @Test
    void testJPARepositoryFindMethods() {
        save("ADD", "LengthUnit", false);
        save("ADD", "WeightUnit", true);
        save("COMPARE", "LengthUnit", false);
        assertEquals(2, repository.findByCreatedByAndOperation(USER, "ADD").size());
        assertEquals(2, repository.findByCreatedByAndThisMeasurementType(USER, "LengthUnit").size());
        assertEquals(1, repository.countByCreatedByAndOperationAndIsErrorFalse(USER, "ADD"));
        assertEquals("WeightUnit", repository.findByCreatedByAndIsErrorTrue(USER).get(0).getThisMeasurementType());
    }

    @Test
    void testJPARepositoryCustomQuery() {
        save("ADD", "LengthUnit", false);
        save("ADD", "WeightUnit", true);
        List<QuantityMeasurementEntity> found = repository.findSuccessfulByOperation("ADD");
        assertEquals(1, found.size());
        assertEquals("LengthUnit", found.get(0).getThisMeasurementType());
    }

    @Test
    void testFindByCreatedAtAfter() {
        save("ADD", "LengthUnit", false);
        assertEquals(1, repository.findByCreatedAtAfter(LocalDateTime.now().minusHours(1)).size());
        assertEquals(0, repository.findByCreatedAtAfter(LocalDateTime.now().plusHours(1)).size());
    }

    @Test
    void testDatabaseInitialization_SchemaCreated() {
        List<String> indexes = jdbc.queryForList(
                "SELECT LOWER(index_name) FROM information_schema.indexes", String.class);
        assertTrue(indexes.containsAll(List.of("idx_operation", "idx_measurement_type", "idx_created_at")));
    }

    @Test
    void testHistoryOfOthersIsNotFound() {
        save("ADD", "LengthUnit", true);
        String other = "ravi@example.com";
        assertEquals(0, repository.findByCreatedByAndOperation(other, "ADD").size());
        assertEquals(0, repository.findByCreatedByAndThisMeasurementType(other, "LengthUnit").size());
        assertEquals(0, repository.findByCreatedByAndIsErrorTrue(other).size());
        assertEquals(0, repository.countByCreatedByAndOperationAndIsErrorFalse(other, "ADD"));
    }
}
